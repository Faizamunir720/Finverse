package com.mycompany.finverse.audio;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.prefs.Preferences;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Soft UI / feedback sounds. Clips preloaded at startup; mute + volume in Preferences.
 * Assets under /sounds/*.wav — soft-attack tones (Kenney Interface/Casino aesthetic;
 * synthesized for Clip + gentle envelopes when pack mirrors are unavailable).
 */
public final class SoundManager {
    private static final Logger log = LoggerFactory.getLogger(SoundManager.class);
    // PREFS must be initialized before INSTANCE (static field order matters)
    private static final Preferences PREFS = Preferences.userRoot().node("finverse/audio");
    private static final SoundManager INSTANCE = new SoundManager();

    public static final String UI_CLICK = "ui_click";
    public static final String QUIZ_CORRECT = "quiz_correct";
    public static final String QUIZ_WRONG = "quiz_wrong";
    public static final String LESSON_STEP = "lesson_step";
    public static final String UNIT_COMPLETE = "unit_complete";
    public static final String BADGE_UNLOCK = "badge_unlock";
    public static final String LEVEL_UP = "level_up";
    public static final String DEPOSIT = "deposit";
    public static final String WITHDRAW = "withdraw";
    public static final String TRADE_BUY = "trade_buy";
    public static final String TRADE_SELL = "trade_sell";
    public static final String MARKET_OPEN = "market_open";
    public static final String MARKET_CLOSE = "market_close";

    private final Map<String, byte[]> pcm = new ConcurrentHashMap<>();
    private volatile boolean muted;
    private volatile float volume; // 0..1

    private SoundManager() {
        muted = PREFS.getBoolean("muted", false);
        volume = (float) PREFS.getDouble("volume", 0.7);
        preload(UI_CLICK, QUIZ_CORRECT, QUIZ_WRONG, LESSON_STEP, UNIT_COMPLETE,
                BADGE_UNLOCK, LEVEL_UP, DEPOSIT, WITHDRAW, TRADE_BUY, TRADE_SELL,
                MARKET_OPEN, MARKET_CLOSE);
    }

    public static SoundManager get() {
        return INSTANCE;
    }

    private void preload(String... names) {
        for (String name : names) {
            String path = "/sounds/" + name + ".wav";
            try (InputStream in = SoundManager.class.getResourceAsStream(path)) {
                if (in == null) {
                    log.warn("Missing sound: {}", path);
                    continue;
                }
                pcm.put(name, in.readAllBytes());
            } catch (Exception e) {
                log.warn("Failed to preload {}: {}", name, e.getMessage());
            }
        }
        log.info("SoundManager ready — {} clips, muted={}, vol={}",
                pcm.size(), muted, volume);
    }

    public void play(String eventName) {
        if (muted || eventName == null) {
            return;
        }
        byte[] data = pcm.get(eventName);
        if (data == null) {
            return;
        }
        // Play off EDT so Clip open never stalls UI
        new Thread(() -> playBytes(data), "sfx-" + eventName).start();
    }

    private void playBytes(byte[] data) {
        try (AudioInputStream ais = AudioSystem.getAudioInputStream(
                new BufferedInputStream(new ByteArrayInputStream(data)))) {
            Clip clip = AudioSystem.getClip();
            clip.open(ais);
            applyVolume(clip);
            clip.start();
            // allow clip to finish then release
            clip.addLineListener(ev -> {
                if (ev.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
                    clip.close();
                }
            });
        } catch (Exception e) {
            log.debug("play failed: {}", e.getMessage());
        }
    }

    private void applyVolume(Clip clip) {
        try {
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                float v = Math.max(0.0001f, Math.min(1f, volume));
                float db = (float) (20.0 * Math.log10(v));
                db = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db));
                gain.setValue(db);
            }
        } catch (Exception ignored) {
        }
    }

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        PREFS.putBoolean("muted", muted);
    }

    public float getVolume() {
        return volume;
    }

    public void setVolume(float volume) {
        this.volume = Math.max(0f, Math.min(1f, volume));
        PREFS.putDouble("volume", this.volume);
    }

    public void toggleMute() {
        setMuted(!muted);
    }
}
