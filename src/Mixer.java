import java.awt.*;

public class Mixer extends Obj {
	public int r = 24;
	public double gl = 0;
	public Color c;

	public Mixer(double cx, double cy) {
		x = cx;
		y = cy;
		Color[] cs = { new Color(255, 100, 255), new Color(100, 255, 100), new Color(100, 100, 255),
				new Color(255, 255, 100), new Color(100, 255, 255) };
		c = cs[(int) (Math.random() * cs.length)];
	}

	@Override
	public double getT(double rx, double ry, double dx, double dy) {
		return Game.gc(rx, ry, dx, dy, x, y, r);
	}

	@Override
	public void draw(Graphics2D g) {
		if (gl > 0) {
			g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (gl * 100)));
			g.fillOval((int) (x - r - 15), (int) (y - r - 15), (r + 15) * 2, (r + 15) * 2);
		}
		g.setColor(new Color(30, 30, 45));
		g.fillOval((int) (x - r), (int) (y - r), r * 2, r * 2);
		g.setColor(c);
		g.setStroke(new BasicStroke(4));
		g.drawOval((int) (x - r), (int) (y - r), r * 2, r * 2);
		g.setColor(Color.WHITE);
		g.setStroke(new BasicStroke(2));
		g.drawLine((int) x - 10, (int) y, (int) x + 10, (int) y);
		g.drawLine((int) x, (int) y - 10, (int) x, (int) y + 10);
		g.fillOval((int) x - 4, (int) y - 4, 8, 8);
	}
}