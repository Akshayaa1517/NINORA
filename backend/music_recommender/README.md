# NINORA Personalized Music Recommender Backend (FastAPI + NCF)

This directory holds the optional Python backend blueprint that connects to NINORA's Android music feature:

```text
Android App (Kotlin / Compose / Media3)
  → Local Room v5 (offline-first) + Firebase Firestore adapter (when configured)
  → FastAPI Recommendation Backend (POST /v1/recommendations)
  → TensorFlow/Keras Neural Collaborative Filtering (NeuMF) Model
  → Ranked Song IDs returned to Android
```

## Status: What Works Immediately vs. External Setup Needed

### Ready immediately in the Android app
- Offline-first Room v5 persistence (`music_songs`, `music_preferences`, `music_listening_history`) with `MIGRATION_4_5` preserving all existing app tables.
- Accessible elderly-friendly **Music for You** home screen, **Music Preferences** first-run setup (languages, genres, optional devotional preferences, favourite artists/songs, history consent), and full **Media3 / ExoPlayer** player screen.
- Clean `MusicRecommendationService` interface with a transparent `PreferenceFallbackRecommendationEngine` (never pretends to be a trained NCF model, never penalizes skips/unplayed songs, never infers mood/medical status).
- Real playback with SoundHelix authorised demo MP3 streams clearly marked `DEMO`.
- Firestore security rule templates updated in `firebase/firestore.rules`.

### Still required for full production deployment
1. **Licensed Music Catalogue:** Replace `DemoMusicCatalog` in `app/.../data/music/MusicCatalogConfig.kt` with legally authorised audio URLs (e.g., licensed CDN or Firestore `/songs` collection).
2. **Firebase Configuration:** Place your real `google-services.json` in `app/`, add the Google Services plugin + Firebase Firestore dependencies, deploy `firebase/firestore.rules`, and bind a Firestore implementation of `MusicCloudSyncService` in `AppModules.kt`.
3. **Train the NCF Model:** Collect consented positive interaction logs (`PLAY`, `LIKE`, `REPLAY`), train `build_ncf_model()` from `ncf_model.py`, export the Keras model + `{ "user_index": {...}, "song_index": {...} }` encoder JSON.
4. **Host the FastAPI Backend:** Set environment variables (never hardcode secrets in Android):
   - `NCF_MODEL_PATH=/path/to/ninora_neumf_v1.keras`
   - `NCF_ENCODERS_PATH=/path/to/encoders.json`
   - Run: `uvicorn main:app --host 0.0.0.0 --port 8000`
5. **Point Android to the Backend:** Pass `-Pninora.musicRecommenderBaseUrl=https://your-host` (or add `ninora.musicRecommenderBaseUrl=...` in `gradle.properties`). Leaving it empty cleanly keeps the local preference fallback active.

## Running Locally
```bash
cd backend/music_recommender
python -m venv .venv
source .venv/bin/activate  # On Windows: .venv\Scripts\activate
pip install -r requirements.txt
uvicorn main:app --reload --port 8000
```
Check `http://localhost:8000/health` to confirm whether NCF weights are loaded.
