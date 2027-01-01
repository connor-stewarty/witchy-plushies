#!/usr/bin/env python3
"""Generate an original short plushie squeak as Ogg Vorbis.

The sound is synthesized from scratch (no third-party samples) and is released
with the rest of this project under the MIT license.
"""

from __future__ import annotations

import math
import shutil
import struct
import subprocess
import wave
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUT_DIR = ROOT / "src/main/resources/assets/witchyplushies/sounds"
WAV_PATH = OUT_DIR / "plushie_squeak.wav"
OGG_PATH = OUT_DIR / "plushie_squeak.ogg"
SAMPLE_RATE = 44100
DURATION = 0.18


def synthesize() -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    n_samples = int(SAMPLE_RATE * DURATION)
    frames = bytearray()
    for i in range(n_samples):
        t = i / SAMPLE_RATE
        # Fast upward chirp with a tiny second harmonic, like a rubber toy.
        freq = 780.0 + 920.0 * (t / DURATION)
        envelope = math.sin(math.pi * min(1.0, t / DURATION)) ** 1.4
        attack = min(1.0, t / 0.012)
        release = min(1.0, (DURATION - t) / 0.05)
        sample = (
            0.62 * math.sin(2.0 * math.pi * freq * t)
            + 0.18 * math.sin(4.0 * math.pi * freq * t)
        )
        value = int(max(-1.0, min(1.0, sample * envelope * attack * release)) * 32767)
        frames.extend(struct.pack("<h", value))

    with wave.open(str(WAV_PATH), "w") as wav:
        wav.setnchannels(1)
        wav.setsampwidth(2)
        wav.setframerate(SAMPLE_RATE)
        wav.writeframes(frames)


def encode_ogg() -> None:
    ffmpeg = shutil.which("ffmpeg")
    if not ffmpeg:
        raise SystemExit("ffmpeg is required to encode plushie_squeak.ogg")
    subprocess.check_call(
        [
            ffmpeg,
            "-y",
            "-i",
            str(WAV_PATH),
            "-c:a",
            "libvorbis",
            "-q:a",
            "4",
            str(OGG_PATH),
        ],
        stdout=subprocess.DEVNULL,
        stderr=subprocess.DEVNULL,
    )
    WAV_PATH.unlink(missing_ok=True)


def main() -> None:
    if OGG_PATH.exists():
        print(f"Keeping existing sound {OGG_PATH}")
        return
    synthesize()
    encode_ogg()
    print(f"Wrote {OGG_PATH}")


if __name__ == "__main__":
    main()
