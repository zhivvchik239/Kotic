import java.awt.*;

public class Prism extends Obj {
	public int r = 20;

	public Prism(double cx, double cy) {
		x = cx;
		y = cy;
	}

	@Override
	public double getT(double rx, double ry, double dx, double dy) {
		return Game.gc(rx, ry, dx, dy, x, y, r);
	}

	@Override
	public void draw(Graphics2D g) {
		int[] px = { (int) x, (int) (x - r), (int) (x + r) };
		int[] py = { (int) (y - r), (int) (y + r), (int) (y + r) };
		g.setColor(new Color(200, 200, 255, 200));
		g.fillPolygon(px, py, 3);
		g.setColor(Color.WHITE);
		g.setStroke(new BasicStroke(2));
		g.drawPolygon(px, py, 3);
		g.fillOval((int) x - 4, (int) y - 4, 8, 8);
	}
}