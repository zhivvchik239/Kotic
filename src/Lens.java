import java.awt.*;
import java.awt.geom.Ellipse2D;

public class Lens extends Obj {
	public int r = 30;

	public Lens(double cx, double cy) {
		x = cx;
		y = cy;
	}

	@Override
	public double getT(double rx, double ry, double dx, double dy) {
		return Game.gc(rx, ry, dx, dy, x, y, r);
	}

	@Override
	public void draw(Graphics2D g) {
		g.setColor(new Color(150, 255, 255, 100));
		g.fill(new Ellipse2D.Double(x - r, y - r / 2, r * 2, r));
		g.setColor(new Color(200, 255, 255, 220));
		g.setStroke(new BasicStroke(2));
		g.draw(new Ellipse2D.Double(x - r, y - r / 2, r * 2, r));
		g.setColor(Color.WHITE);
		g.drawLine((int) x, (int) y - r / 2, (int) x, (int) y + r / 2);
	}
}