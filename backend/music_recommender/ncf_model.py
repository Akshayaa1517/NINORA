"""
Neural Collaborative Filtering (NCF) architecture for NINORA personalized music ranking.

Combines:
- Generalized Matrix Factorization (GMF) branch
- Multi-Layer Perceptron (MLP) branch
to predict implicit positive affinity scores from consented listening interactions.

Ethical rules:
- Train ONLY on consented positive interactions (PLAY, LIKE, REPLAY).
- Do NOT encode SKIP or unplayed tracks as negative dislikes.
- Do NOT attempt to infer emotions, mental condition, or medical status.
"""

from __future__ import annotations

from typing import Tuple


def build_ncf_model(
    num_users: int,
    num_songs: int,
    embedding_dim: int = 32,
    mlp_hidden_units: Tuple[int, ...] = (64, 32, 16),
    learning_rate: float = 1e-3,
):
    """Builds and compiles a TensorFlow/Keras NeuMF (GMF + MLP) model."""
    import tensorflow as tf  # Imported lazily so API server can run fallback without TF

    user_input = tf.keras.layers.Input(shape=(1,), dtype="int32", name="user_id")
    song_input = tf.keras.layers.Input(shape=(1,), dtype="int32", name="song_id")

    # GMF branch
    gmf_user_emb = tf.keras.layers.Embedding(
        input_dim=num_users, output_dim=embedding_dim, name="gmf_user_emb"
    )(user_input)
    gmf_song_emb = tf.keras.layers.Embedding(
        input_dim=num_songs, output_dim=embedding_dim, name="gmf_song_emb"
    )(song_input)
    gmf_vec = tf.keras.layers.Multiply(name="gmf_multiply")(
        [tf.keras.layers.Flatten()(gmf_user_emb), tf.keras.layers.Flatten()(gmf_song_emb)]
    )

    # MLP branch
    mlp_dim = mlp_hidden_units[0] // 2
    mlp_user_emb = tf.keras.layers.Embedding(
        input_dim=num_users, output_dim=mlp_dim, name="mlp_user_emb"
    )(user_input)
    mlp_song_emb = tf.keras.layers.Embedding(
        input_dim=num_songs, output_dim=mlp_dim, name="mlp_song_emb"
    )(song_input)
    mlp_vec = tf.keras.layers.Concatenate(name="mlp_concat")(
        [tf.keras.layers.Flatten()(mlp_user_emb), tf.keras.layers.Flatten()(mlp_song_emb)]
    )
    for idx, units in enumerate(mlp_hidden_units):
        mlp_vec = tf.keras.layers.Dense(units, activation="relu", name=f"mlp_dense_{idx}")(mlp_vec)
        mlp_vec = tf.keras.layers.Dropout(0.2, name=f"mlp_dropout_{idx}")(mlp_vec)

    # NeuMF fusion layer
    fusion = tf.keras.layers.Concatenate(name="neumf_concat")([gmf_vec, mlp_vec])
    output = tf.keras.layers.Dense(1, activation="sigmoid", name="affinity_score")(fusion)

    model = tf.keras.Model(inputs=[user_input, song_input], outputs=output, name="ninora_ncf")
    model.compile(
        optimizer=tf.keras.optimizers.Adam(learning_rate=learning_rate),
        loss="binary_crossentropy",
        metrics=[tf.keras.metrics.AUC(name="auc")],
    )
    return model
