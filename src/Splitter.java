import java.awt.*;
import java.awt.geom.Line2D;

public class Splitter extends Obj {
	public double ln, a, sa, x1, y1, x2, y2;
	public int k = 1;
	public double gl = 0;

	public Splitter(double cx, double cy, double l, double aa) {
		x = cx;
		y = cy;
		ln = l;
		a = aa;
		sa = aa;
		up();
	}

	public void up() {
		x1 = x - (ln / 2) * Math.cos(a);
		y1 = y - (ln / 2) * Math.sin(a);
		x2 = x + (ln / 2) * Math.cos(a);
		y2 = y + (ln / 2) * Math.sin(a);
	}

	@Override
	public double getT(double rx, double ry, double dx, double dy) {
		double sx = x2 - x1, sy = y2 - y1;
		double dn = dx * sy - dy * sx;
		if (Math.abs(dn) < 1e-3) {
			double cr = (x1 - rx) * dy - (y1 - ry) * dx;
			if (Math.abs(cr) > 0.5)
				return -1;
			double t1 = (x1 - rx) * dx + (y1 - ry) * dy;
			double t2 = (x2 - rx) * dx + (y2 - ry) * dy;
			double lo = Math.min(t1, t2), hi = Math.max(t1, t2);
			if (hi < 0.01)
				return -1;
			return Math.max(lo, 0.01);
		}
		double t = ((x1 - rx) * sy - (y1 - ry) * sx) / dn;
		double u = ((x1 - rx) * dy - (y1 - ry) * dx) / dn;
		if (t > 0.01 && u >= -0.001 && u <= 1.001)
			return t;
		return -1;
	}

	@Override
	public void draw(Graphics2D g) {
		if (gl > 0) {
			g.setColor(new Color(255, 0, 255, (int) (gl * 100)));
			g.fillOval((int) x - 30, (int) y - 30, 60, 60);
		}
		g.setColor(Color.MAGENTA);
		g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(new Line2D.Double(x1, y1, x2, y2));
		g.setColor(new Color(255, 0, 255, 80));
		g.fillOval((int) x - 18, (int) y - 18, 36, 36);
		g.setColor(Color.WHITE);
		g.setStroke(new BasicStroke(2));
		g.drawOval((int) x - 18, (int) y - 18, 36, 36);
		g.setFont(new Font("Arial", Font.BOLD, 14));
		g.setColor(Color.WHITE);
		g.drawString(k == 0 ? "1" : "2", (int) x - 5, (int) y + 6);
	}
}