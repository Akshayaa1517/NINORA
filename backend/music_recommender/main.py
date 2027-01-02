"""
NINORA Music Recommendation API (FastAPI + optional TensorFlow/Keras NCF model).

Matches the Android client contract in FastApiNcfRecommendationService:
    POST /v1/recommendations
    GET  /health

Honesty guarantee:
- If no trained NCF model weights are configured (NCF_MODEL_PATH / NCF_ENCODERS_PATH),
  this service explicitly returns `"source": "preference_fallback"` instead of pretending
  that an AI model produced the ranking.
- Skipped and unplayed songs are NEVER penalized as dislikes.
"""

from __future__ import annotations

import json
import os
from typing import Dict, List, Optional

from fastapi import FastAPI
from pydantic import BaseModel, Field

app = FastAPI(title="NINORA NCF Music Recommender", version="1.0.0")

NCF_MODEL_PATH = os.getenv("NCF_MODEL_PATH", "")
NCF_ENCODERS_PATH = os.getenv("NCF_ENCODERS_PATH", "")

_ncf_model = None
_user_index: Dict[str, int] = {}
_song_index: Dict[str, int] = {}


def _try_load_ncf_model() -> None:
    global _ncf_model, _user_index, _song_index
    if not (NCF_MODEL_PATH and NCF_ENCODERS_PATH):
        return
    if not (os.path.exists(NCF_MODEL_PATH) and os.path.exists(NCF_ENCODERS_PATH)):
        return
    try:
        import tensorflow as tf

        _ncf_model = tf.keras.models.load_model(NCF_MODEL_PATH)
        with open(NCF_ENCODERS_PATH, "r", encoding="utf-8") as fh:
            encoders = json.load(fh)
        _user_index = encoders.get("user_index", {})
        _song_index = encoders.get("song_index", {})
    except Exception:
        _ncf_model = None


_try_load_ncf_model()


class InteractionPayload(BaseModel):
    song_id: str
    action_type: str  # PLAY | LIKE | UNLIKE | REPLAY | SKIP
    timestamp: int = 0
    listening_duration_ms: int = 0


class RecommendationRequest(BaseModel):
    user_id: str
    preferred_languages: List[str] = Field(default_factory=list)
    favourite_genres: List[str] = Field(default_factory=list)
    favourite_artists: List[str] = Field(default_factory=list)
    favourite_songs: List[str] = Field(default_factory=list)
    devotional_preferences: List[str] = Field(default_factory=list)
    listening_history: List[InteractionPayload] = Field(default_factory=list)
    candidate_song_ids: List[str] = Field(default_factory=list)
    top_k: int = 20


class ScoredItem(BaseModel):
    song_id: str
    score: float
    reason: Optional[str] = None


class RecommendationResponse(BaseModel):
    model_name: str
    source: str  # "ncf_backend" or "preference_fallback"
    items: List[ScoredItem]


@app.get("/health")
def health():
    return {
        "status": "ok",
        "ncf_model_loaded": _ncf_model is not None,
        "indexed_users": len(_user_index),
        "indexed_songs": len(_song_index),
    }


@app.post("/v1/recommendations", response_model=RecommendationResponse)
def recommend(req: RecommendationRequest) -> RecommendationResponse:
    if not req.candidate_song_ids:
        return RecommendationResponse(
            model_name="none",
            source="preference_fallback",
            items=[],
        )

    # Use real NCF inference only if weights and ID encoders exist for this user.
    if _ncf_model is not None and req.user_id in _user_index:
        import numpy as np

        u_idx = _user_index[req.user_id]
        scored_items: List[ScoredItem] = []
        known_ids = [sid for sid in req.candidate_song_ids if sid in _song_index]

        if known_ids:
            u_arr = np.full(shape=(len(known_ids), 1), fill_value=u_idx, dtype=np.int32)
            s_arr = np.array([[_song_index[sid]] for sid in known_ids], dtype=np.int32)
            preds = _ncf_model.predict([u_arr, s_arr], verbose=0).reshape(-1)
            for sid, score in zip(known_ids, preds):
                scored_items.append(
                    ScoredItem(
                        song_id=sid,
                        score=float(score),
                        reason="Ranked by NCF model",
                    )
                )

            scored_items.sort(key=lambda item: item.score, reverse=True)
            return RecommendationResponse(
                model_name="ninora_neumf_v1",
                source="ncf_backend",
                items=scored_items[: req.top_k],
            )

    # Honest fallback: only counts positive engagement; SKIP carries zero negative penalty.
    positive_scores: Dict[str, float] = {sid: 0.0 for sid in req.candidate_song_ids}
    fav_set = set(req.favourite_songs)
    for sid in positive_scores:
        if sid in fav_set:
            positive_scores[sid] += 2.0

    for event in req.listening_history:
        if event.song_id not in positive_scores:
            continue
        if event.action_type == "LIKE":
            positive_scores[event.song_id] += 1.5
        elif event.action_type == "REPLAY":
            positive_scores[event.song_id] += 1.0
        elif event.action_type == "PLAY":
            positive_scores[event.song_id] += 0.4
        # SKIP and UNLIKE intentionally apply zero negative penalty here.

    items = [
        ScoredItem(
            song_id=sid,
            score=score,
            reason="Based on favourites & plays" if score > 0 else "Catalog suggestion",
        )
        for sid, score in positive_scores.items()
    ]
    items.sort(key=lambda item: item.score, reverse=True)
    return RecommendationResponse(
        model_name="preference_fallback",
        source="preference_fallback",
        items=items[: req.top_k],
    )
