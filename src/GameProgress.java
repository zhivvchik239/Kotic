import java.io.*;

public class GameProgress {
	public static int lv = 1;

	public static void save() {
		try (PrintWriter out = new PrintWriter(new FileWriter("progress.txt"))) {
			out.println(lv);
		} catch (Exception e) {
			System.out.println("Ошибка сохранения прогресса");
		}
	}

	public static void load() {
		try (BufferedReader br = new BufferedReader(new FileReader("progress.txt"))) {
			String s = br.readLine();
			if (s != null) {
				lv = Integer.parseInt(s.trim());
			}
		} catch (Exception e) {
			lv = 1;
		}
	}
}