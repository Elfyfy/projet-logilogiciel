package engine;

import javax.sound.sampled.*;

public class SoundManager {

    private static volatile int volume = 100;
    private static Clip musique;
    private static String musiqueCourante = "";

    public static int getVolume() {
        return volume;
    }

    public static void setVolume(int pourcentage) {
        volume = Math.max(0, Math.min(100, pourcentage));
        appliquerVolumeMusique();
    }

    private static void appliquerVolumeMusique() {
        if (musique != null && musique.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gain = (FloatControl) musique.getControl(FloatControl.Type.MASTER_GAIN);
            float db = volume == 0 ? gain.getMinimum() : (float) (20.0 * Math.log10(volume / 100.0)) - 8f;
            gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
        }
    }

    public static void playMusic(String fichier) {
        System.out.println("playMusic : " + fichier);
        if (fichier.equals(musiqueCourante) && musique != null) return;
        stopMusic();
        try {
            java.net.URL url = SoundManager.class.getResource("/sounds/" + fichier);
            System.out.println("ressource : " + url);
            AudioInputStream audio = AudioSystem.getAudioInputStream(url);
            musique = AudioSystem.getClip();
            musique.open(audio);
            appliquerVolumeMusique();
            musique.loop(Clip.LOOP_CONTINUOUSLY);
            musiqueCourante = fichier;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void stopMusic() {
        if (musique != null) {
            musique.stop();
            musique.close();
            musique = null;
        }
        musiqueCourante = "";
    }

    public static void playSound(String fichier) {
        if (volume == 0) return;
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(
                SoundManager.class.getResource("/sounds/" + fichier)
            );

            Clip clip = AudioSystem.getClip();
            clip.open(audio);

            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                float db = (float) (20.0 * Math.log10(volume / 100.0));
                gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
            }

            clip.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}