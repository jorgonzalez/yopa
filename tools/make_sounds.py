#!/usr/bin/env python3
"""Generate the game sounds in app/src/main/res/raw (no recordings, no licences needed).

  sfx_success.wav  short "ta-da" after a correct answer
  sfx_fanfare.wav  longer fanfare when a round is completed

Run:  python3 tools/make_sounds.py
"""
import math
import struct
import wave
from pathlib import Path

RATE = 22050
OUT = Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "res" / "raw"


def note(freqs, seconds, attack=0.01, release=0.25):
    """Sum of sine waves with a short attack and an exponential release."""
    n = int(RATE * seconds)
    samples = []
    for i in range(n):
        t = i / RATE
        env = min(1.0, t / attack) if attack else 1.0
        env *= math.exp(-3.0 * max(0.0, t - (seconds - release)) / release) if t > seconds - release else 1.0
        v = sum(math.sin(2 * math.pi * f * t) for f in freqs) / len(freqs)
        samples.append(v * env * 0.6)
    return samples


def write(name, parts):
    data = []
    for p in parts:
        data.extend(p)
    peak = max(1e-9, max(abs(x) for x in data))
    with wave.open(str(OUT / name), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(b"".join(struct.pack("<h", int(x / peak * 30000)) for x in data))
    print("wrote", name, f"{len(data) / RATE:.2f}s")


C5, E5, G5, C6, E6, G6 = 523.25, 659.25, 783.99, 1046.5, 1318.5, 1568.0

# ta - da - da - DAAA: three quick notes, then a held major chord
write("sfx_success.wav", [
    note([C5], 0.10, release=0.05),
    note([E5], 0.10, release=0.05),
    note([G5], 0.10, release=0.05),
    note([C6, E6, G6], 0.80, release=0.6),
])

# a round completed: a bigger fanfare with a longer chord
write("sfx_fanfare.wav", [
    note([C5], 0.14, release=0.05),
    note([C5], 0.14, release=0.05),
    note([C5], 0.14, release=0.05),
    note([G5], 0.28, release=0.1),
    note([C6, E6, G6], 1.6, release=1.0),
])
