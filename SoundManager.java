import javax.sound.sampled.*;
import java.io.File;

public class SoundManager {
    private static Clip bgmClip;

    // Memutar Sound Effect (Sekali putar)
    public static void playSound(String filename) {
        try {
            File soundFile = new File(filename);
            if (soundFile.exists()) {
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);
                clip.start();
            }
        } catch (Exception e) {
            System.out.println("Sound error: " + e.getMessage());
        }
    }

    // Memutar BGM (Looping)
    public static void playBGM(String filename) {
        try {
            if (bgmClip != null && bgmClip.isRunning()) return; // Jangan play kalau sudah jalan

            File soundFile = new File(filename);
            if (soundFile.exists()) {
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
                bgmClip = AudioSystem.getClip();
                bgmClip.open(audioIn);
                bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
                bgmClip.start();
            }
        } catch (Exception e) {
            System.out.println("BGM error: " + e.getMessage());
        }
    }

    public static void stopBGM() {
        if (bgmClip != null && bgmClip.isRunning()) {
            bgmClip.stop();
        }
    }
    
    public static void resumeBGM() {
        if (bgmClip != null && !bgmClip.isRunning()) {
            bgmClip.setMicrosecondPosition(0);
            bgmClip.start();
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }
}