import java.awt.Graphics2D;

public abstract class Obj {
	public double x, y;

	public abstract double getT(double rx, double ry, double dx, double dy);

	public abstract void draw(Graphics2D g);
}