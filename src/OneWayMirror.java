import java.awt.*;
import java.awt.geom.Line2D;

public class OneWayMirror extends Obj {
	public double ln, a, x1, y1, x2, y2;

	public OneWayMirror(double cx, double cy, double l, double aa) {
		x = cx;
		y = cy;
		ln = l;
		a = aa;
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
		if (Math.abs(dn) < 1e-3)
			return -1;
		double t = ((x1 - rx) * sy - (y1 - ry) * sx) / dn;
		double u = ((x1 - rx) * dy - (y1 - ry) * dx) / dn;
		if (t > 0.01 && u >= -0.001 && u <= 1.001)
			return t;
		return -1;
	}

	@Override
	public void draw(Graphics2D g) {
		g.setColor(new Color(255, 150, 50));
		g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(new Line2D.Double(x1, y1, x2, y2));

		// Рисуем стрелочку, показывающую лицевую сторону
		double nx = -Math.sin(a), ny = Math.cos(a);
		int cx = (int) (x + nx * 15), cy = (int) (y + ny * 15);
		g.setColor(Color.WHITE);
		g.setFont(new Font("Arial", Font.BOLD, 14));
		g.drawString("▲", cx - 7, cy + 5);
	}
}