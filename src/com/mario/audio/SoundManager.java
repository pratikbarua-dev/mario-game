package com.mario.audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Core Java synthesized retro sound effects using javax.sound.sampled.
 * Runs asynchronously and fails silently if no audio device is present.
 */
public class SoundManager {
    private boolean muted = false;

    public boolean isMuted() {
        return muted;
    }

    public void toggleMute() {
        muted = !muted;
    }

    public void playJump() {
        playSweep(320, 660, 110, 0.14);
    }

    public void playCoin() {
        playSequence(new int[]{988, 1319}, new int[]{65, 130}, 0.14);
    }

    public void playStomp() {
        playSweep(240, 95, 95, 0.16);
    }

    public void playBump() {
        playSweep(150, 90, 75, 0.16);
    }

    public void playBreak() {
        playSweep(280, 70, 120, 0.18);
    }

    public void playPowerUpSpawn() {
        playSequence(new int[]{440, 554, 659}, new int[]{55, 55, 70}, 0.12);
    }

    public void playPowerUp() {
        playSequence(new int[]{523, 659, 784, 1046}, new int[]{60, 60, 60, 120}, 0.14);
    }

    public void playHurt() {
        playSequence(new int[]{340, 260, 180}, new int[]{70, 70, 120}, 0.16);
    }

    public void playStageClear() {
        playSequence(new int[]{523, 659, 784, 1046, 784, 1046}, new int[]{90, 90, 90, 140, 90, 220}, 0.15);
    }

    private void playSweep(double startHz, double endHz, int durationMs, double volume) {
        if (muted) return;
        Thread t = new Thread(() -> {
            try {
                float sampleRate = 22050f;
                AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
                try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                    line.open(format);
                    line.start();
                    int samples = (int) (sampleRate * durationMs / 1000.0);
                    byte[] buf = new byte[samples];
                    double phase = 0;
                    for (int i = 0; i < samples; i++) {
                        double progress = (double) i / samples;
                        double freq = startHz + (endHz - startHz) * progress;
                        phase += 2.0 * Math.PI * freq / sampleRate;
                        double env = 1.0 - progress;
                        // Square-ish retro wave
                        double val = Math.sin(phase) >= 0 ? 1.0 : -1.0;
                        buf[i] = (byte) (val * 127 * volume * env);
                    }
                    line.write(buf, 0, buf.length);
                    line.drain();
                }
            } catch (Exception ignored) {
                // Audio device unavailable (e.g., headless system)
            }
        }, "sfx-sweep");
        t.setDaemon(true);
        t.start();
    }

    private void playSequence(int[] freqs, int[] durationsMs, double volume) {
        if (muted) return;
        Thread t = new Thread(() -> {
            try {
                float sampleRate = 22050f;
                AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
                try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                    line.open(format);
                    line.start();
                    for (int n = 0; n < freqs.length; n++) {
                        int samples = (int) (sampleRate * durationsMs[n] / 1000.0);
                        byte[] buf = new byte[samples];
                        double phase = 0;
                        for (int i = 0; i < samples; i++) {
                            double progress = (double) i / samples;
                            phase += 2.0 * Math.PI * freqs[n] / sampleRate;
                            double val = Math.sin(phase) >= 0 ? 1.0 : -1.0;
                            double env = Math.min(1.0, (1.0 - progress) * 1.4);
                            buf[i] = (byte) (val * 127 * volume * env);
                        }
                        line.write(buf, 0, buf.length);
                    }
                    line.drain();
                }
            } catch (Exception ignored) {
                // Audio device unavailable
            }
        }, "sfx-seq");
        t.setDaemon(true);
        t.start();
    }
}
