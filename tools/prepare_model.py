import hashlib
import json
from pathlib import Path
import basic_pitch
import onnxruntime as ort

root = Path(basic_pitch.__file__).parent
models = sorted(root.rglob("*.onnx"))
if len(models) != 1:
    raise RuntimeError(f"Expected one bundled ONNX model, found {models}")
model = models[0]
session = ort.InferenceSession(str(model), providers=["CPUExecutionProvider"])
def describe(nodes):
    return [{"name": n.name, "shape": n.shape, "type": n.type} for n in nodes]
dest = Path("app/src/main/assets")
dest.mkdir(parents=True, exist_ok=True)
data = model.read_bytes()
(dest / "basic_pitch.onnx").write_bytes(data)
manifest = {"source": "basic-pitch==0.4.0", "sha256": hashlib.sha256(data).hexdigest(),
            "inputs": describe(session.get_inputs()), "outputs": describe(session.get_outputs())}
(dest / "basic_pitch_manifest.json").write_text(json.dumps(manifest, indent=2))
print(json.dumps(manifest, indent=2))
