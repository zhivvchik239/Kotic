import java.awt.Color;

public class Ray {
	public double x, y, dx, dy;
	public Color c;
	public int wr;
	public boolean wn, mn;

	public Ray(double x, double y, double dx, double dy, Color c, int wr, boolean wn, boolean mn) {
		this.x = x;
		this.y = y;
		double l = Math.hypot(dx, dy);
		if (l == 0)
			l = 1;
		this.dx = dx / l;
		this.dy = dy / l;
		this.c = c;
		this.wr = wr;
		this.wn = wn;
		this.mn = mn;
	}
}