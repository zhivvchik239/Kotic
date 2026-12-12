import java.awt.Color;
import java.awt.geom.Line2D;

public class Segment {
	public Line2D.Double l;
	public Color c;
	public boolean mn;

	public Segment(Line2D.Double l, Color c, boolean mn) {
		this.l = l;
		this.c = c;
		this.mn = mn;
	}
}