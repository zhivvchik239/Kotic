import java.awt.*;

public class Receiver {
	public double x, y;
	public int w = 60, h = 60;
	public Color c;
	public boolean hit = false;
	public double hitAnim = 0;

	public Receiver(double x, double y, Color c) {
		this.x = x;
		this.y = y;
		this.c = c;
	}

	public void draw(Graphics2D g) {
		int cx = (int) x + w / 2, cy = (int) y + h / 2;

		// Металлическое крепление (основа)
		g.setColor(new Color(30, 30, 45));
		g.fillRoundRect((int) x, (int) y, w, h, 15, 15);
		g.setColor(new Color(60, 60, 80));
		g.setStroke(new BasicStroke(2));
		g.drawRoundRect((int) x, (int) y, w, h, 15, 15);

		// Внутреннее затемнение
		g.setColor(new Color(15, 15, 25));
		g.fillOval(cx - 20, cy - 20, 40, 40);

		// Кольца при попадании
		if (hitAnim > 0) {
			g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (hitAnim * 150)));
			g.setStroke(new BasicStroke(2));
			int size = 40 + (int) ((1 - hitAnim) * 80);
			g.drawOval(cx - size / 2, cy - size / 2, size, size);

			g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (hitAnim * 80)));
			g.setStroke(new BasicStroke(1));
			int size2 = 40 + (int) ((1 - hitAnim) * 50);
			g.drawOval(cx - size2 / 2, cy - size2 / 2, size2, size2);
		}

		// Свечение, если активирован
		if (hit) {
			g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 80));
			g.fillOval(cx - 18, cy - 18, 36, 36);
		}

		// Неоновое кольцо
		g.setColor(c);
		g.setStroke(new BasicStroke(3));
		g.drawOval(cx - 16, cy - 16, 32, 32);

		// Ядро
		g.setColor(hit ? Color.WHITE : new Color(50, 50, 70));
		g.fillOval(cx - 8, cy - 8, 16, 16);

		// Блик (чтобы было объемное)
		g.setColor(new Color(255, 255, 255, 150));
		g.fillOval(cx - 6, cy - 6, 6, 6);
	}
}