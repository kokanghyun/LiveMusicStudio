# Offline AI transcription

Use a pinned, licensed Basic Pitch model after verifying the upstream model signature, preprocessing and decoder. Do not treat FFT peaks as AI transcription. Target mono 22050 Hz PCM, overlapping windows, model-specific input and output shapes verified against the selected artifact. Preserve onset/frame outputs and decode note events using the upstream reference algorithm before optimizing Android inference. Compare identical WAV fixtures with upstream Python output; report onset F1 (50 ms tolerance), onset+offset F1, pitch precision/recall, runtime and memory. Include silence, chords, octaves, real licensed piano and mixed music. Model license, checksum, attribution and offline availability must be recorded. Do not enable AI mode until parity and device tests pass.

Common event: MIDI pitch 0–127, onset seconds, offset seconds, confidence. Guitar and drum adapters must not assume piano pitch semantics.

Current status: model not bundled; no AI inference implemented. FFT remains experimental fallback.
