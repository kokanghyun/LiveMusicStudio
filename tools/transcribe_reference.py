"""Offline desktop reference; not Android inference."""
import argparse
import json
from pathlib import Path
from basic_pitch.inference import predict

def main():
    p = argparse.ArgumentParser()
    p.add_argument("audio", type=Path)
    p.add_argument("output", type=Path)
    args = p.parse_args()
    _, _, notes = predict(str(args.audio))
    events = [{"midi": int(n[2]), "onsetSeconds": float(n[0]),
               "offsetSeconds": float(n[1]), "confidence": float(n[3])}
              for n in notes if n[1] > n[0]]
    args.output.write_text(json.dumps({"schema": 1, "engine": "basic-pitch",
                                      "events": events}, indent=2), encoding="utf-8")
if __name__ == "__main__":
    main()
