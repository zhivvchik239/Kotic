import java.awt.*;

public class Diamond extends Obj {
	public int r = 25;
	public double gl = 0;

	public Diamond(double cx, double cy) {
		x = cx;
		y = cy;
	}

	@Override
	public double getT(double rx, double ry, double dx, double dy) {
		return Game.gc(rx, ry, dx, dy, x, y, r);
	}

	@Override
	public void draw(Graphics2D g) {
		if (gl > 0) {
			g.setColor(new Color(100, 255, 200, (int) (gl * 100)));
			g.fillOval((int) x - 45, (int) y - 45, 90, 90);
		}

		// Мягкое постоянное свечение
		g.setColor(new Color(100, 255, 200, 30));
		g.fillOval((int) x - 35, (int) y - 35, 70, 70);

		int[] px = { (int) x, (int) (x + r), (int) x, (int) (x - r) };
		int[] py = { (int) (y - r), (int) y, (int) y + r, (int) y };

		// Градиент внутри алмаза
		GradientPaint gp = new GradientPaint((float) x, (float) y - r, new Color(100, 255, 200, 220), (float) x,
				(float) y + r, new Color(50, 100, 200, 220));
		g.setPaint(gp);
		g.fillPolygon(px, py, 4);

		// Внутренние грани
		g.setColor(new Color(255, 255, 255, 100));
		g.drawLine((int) x, (int) (y - r), (int) x, (int) (y + r));
		g.drawLine((int) (x - r), (int) y, (int) (x + r), (int) y);

		// Яркая обводка
		g.setColor(Color.WHITE);
		g.setStroke(new BasicStroke(2));
		g.drawPolygon(px, py, 4);

		// Блики
		g.setColor(new Color(255, 255, 255, 180));
		g.drawLine((int) x, (int) (y - r + 5), (int) (x - r + 10), (int) y - 5);
		g.drawLine((int) x, (int) (y - r + 5), (int) (x + r - 10), (int) y - 5);

		// Центральная искра
		g.setColor(Color.WHITE);
		g.fillOval((int) x - 5, (int) y - 5, 10, 10);
		g.setColor(new Color(100, 255, 200, 150));
		g.fillOval((int) x - 8, (int) y - 8, 16, 16);
	}
}