
package utils;

import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import java.io.File;

public class MusicPlayer {

    private Clip backgroundClip;

    // Play continuous background music
    public void playBackgroundMusic() {

        try {
            File file = new File(
                "resources/sounds/background.wav"
            );

            backgroundClip = AudioSystem.getClip();

            backgroundClip.open(
                AudioSystem.getAudioInputStream(file)
            );

            backgroundClip.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundClip.start();

        } catch (Exception e) {
            System.out.println(
                "Background music error: " + e.getMessage()
            );
        }
    }

    // Play a short sound effect once
    public void playEffect(String fileName) {

        try {
            File file = new File(
                "resources/sounds/" + fileName
            );

            Clip effectClip = AudioSystem.getClip();

            effectClip.open(
                AudioSystem.getAudioInputStream(file)
            );

            effectClip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    effectClip.close();
                }
            });

            effectClip.start();

        } catch (Exception e) {
            System.out.println(
                "Sound effect error: " + e.getMessage()
            );
        }
    }

    // Stop background music
    public void stopMusic() {

        if (backgroundClip != null) {
            backgroundClip.stop();
            backgroundClip.close();
            backgroundClip = null;
        }
    }
}
