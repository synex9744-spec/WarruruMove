"""Reproduce the five offline sound effects. Uses only the Python standard library."""
import math
from pathlib import Path
import struct
import wave

TARGET = Path(__file__).resolve().parents[1] / "app" / "src" / "main" / "res" / "raw"
TARGET.mkdir(parents=True, exist_ok=True)
RATE = 22050
SOUNDS = {
    "click": [(580, 760, .063)],
    "warn": [(700, 820, .068), (810, 880, .078)],
    "drop": [(510, 100, .165), (210, 88, .13)],
    "win": [(523, 523, .096), (659, 659, .096), (784, 784, .115), (1046, 1046, .38)],
    "lose": [(392, 361, .16), (329, 305, .145), (283, 190, .27)]
}
for key, notes in SOUNDS.items():
    samples = bytearray()
    for a, b, duration in notes:
        for n in range(int(RATE * duration)):
            t = n / RATE
            phase = 2 * math.pi * (a * t + (b - a) * t**2 / (2 * duration))
            wavelet = math.sin(phase) + 0.18 * math.sin(phase * 2) + 0.05 * math.sin(phase * 3)
            env = min(1, t / .005) * min(1, (duration - t) / .035) * math.exp(-1.45*t/duration)
            samples.extend(struct.pack("<h", int(13400 * wavelet * env)))
        samples.extend(b"\0\0"*int(.015*RATE))
    with wave.open(str(TARGET / f"{key}.wav"), "wb") as out:
        out.setparams((1, 2, RATE, 0, "NONE", "not compressed"))
        out.writeframes(samples)
