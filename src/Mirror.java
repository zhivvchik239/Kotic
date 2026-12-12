import java.awt.*;
import java.awt.geom.Line2D;

public class Mirror extends Obj {
	public double ln, a, sa, x1, y1, x2, y2;
	public boolean fx, fr, rt;
	public double rs = 0;
	public Color hc = null;

	public Mirror(double cx, double cy, double l, double aa, boolean f) {
		x = cx;
		y = cy;
		ln = l;
		a = aa;
		sa = aa;
		fx = f;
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
		if (fr)
			g.setColor(new Color(255, 255, 100));
		else if (rt) {
			int p = (int) (Math.sin(System.currentTimeMillis() / 150.0) * 40 + 200);
			p = Math.max(100, Math.min(255, p));
			g.setColor(new Color(255, p, 255));
		} else
			g.setColor(fx ? new Color(255, 100, 100) : Color.CYAN);

		g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(new Line2D.Double(x1, y1, x2, y2));

		// 3D-блик
		double t = System.currentTimeMillis() / 400.0;
		double off = Math.sin(t) * (ln / 3);
		int hx1 = (int) (x1 + Math.cos(a + Math.PI / 2) * off);
		int hy1 = (int) (y1 + Math.sin(a + Math.PI / 2) * off);
		int hx2 = (int) (x1 + Math.cos(a) * ln + Math.cos(a + Math.PI / 2) * off);
		int hy2 = (int) (y1 + Math.sin(a) * ln + Math.sin(a + Math.PI / 2) * off);
		g.setColor(new Color(255, 255, 255, 120));
		g.setStroke(new BasicStroke(2));
		g.draw(new Line2D.Double(hx1, hy1, hx2, hy2));

		g.setColor(Color.WHITE);
		int r = fx ? 6 : 8;
		g.fillOval((int) x1 - r, (int) y1 - r, r * 2, r * 2);
		g.fillOval((int) x2 - r, (int) y2 - r, r * 2, r * 2);

		if (hc != null) {
			g.setColor(hc);
			g.fillOval((int) x - 7, (int) y - 7, 14, 14);
			g.setColor(Color.WHITE);
			g.setStroke(new BasicStroke(1.5f));
			g.drawOval((int) x - 7, (int) y - 7, 14, 14);
		}
	}
}