import javax.sound.sampled.*;
import java.io.File;

public class Sound {
	public static void play(String n) {
		try {
			File f = new File("src/sounds/" + n + ".wav");
			AudioInputStream s = AudioSystem.getAudioInputStream(f);
			Clip c = AudioSystem.getClip();
			c.open(s);
			c.start();
		} catch (Exception e) {
			System.out.println("Нет звука: " + n);
		}
	}
}