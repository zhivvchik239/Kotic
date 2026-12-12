import java.awt.*;

public class Wall extends Obj {
	public int w, h;
	public boolean ex, mv;
	public double bx, by;
	public boolean hz = true;
	public double am = 80, sp = 0.03, ph = 0;

	public Wall(int x, int y, int w, int h) {
		this.x = x;
		this.y = y;
		this.bx = x;
		this.by = y;
		this.w = w;
		this.h = h;
	}

	public void up(double t) {
		if (!mv)
			return;
		double of = Math.sin(t * sp + ph) * am;
		if (hz) {
			x = bx + of;
			y = by;
		} else {
			x = bx;
			y = by + of;
		}
	}

	@Override
	public double getT(double rx, double ry, double dx, double dy) {
		return Game.tr(rx, ry, dx, dy, new Rectangle((int) x, (int) y, w, h));
	}

	@Override
	public void draw(Graphics2D g) {
		Color c1, c2;
		if (ex) {
			c1 = new Color(150, 50, 20);
			c2 = new Color(60, 10, 10);
		} else if (mv) {
			c1 = new Color(40, 60, 100);
			c2 = new Color(20, 30, 60);
		} else {
			c1 = new Color(80, 80, 100);
			c2 = new Color(30, 30, 40);
		}

		GradientPaint gp = new GradientPaint((float) x, (float) y, c1, (float) (x + w), (float) (y + h), c2);
		g.setPaint(gp);
		g.fillRoundRect((int) x, (int) y, w, h, 10, 10);

		if (ex) {
			int cx = (int) x + w / 2;
			int cy = (int) y + h / 2;

			g.setColor(new Color(255, 50, 50, 100));
			g.fillOval(cx - w / 3, cy - h / 3, (int) (w / 1.5), (int) (h / 1.5));

			g.setColor(new Color(255, 180, 50));
			g.setStroke(new BasicStroke(2));
			g.drawRoundRect((int) x, (int) y, w, h, 10, 10);

			if (System.currentTimeMillis() % 500 < 250) {
				g.setColor(Color.YELLOW);
				g.fillOval(cx - 4, cy - 4, 8, 8);
			}
			g.setColor(Color.RED);
			g.fillOval(cx - 8, cy - 8, 16, 16);
			g.setColor(Color.BLACK);
			g.drawLine(cx, (int) y, cx, cy);

		} else if (mv) {
			g.setColor(new Color(150, 200, 255, 150));
			g.setStroke(new BasicStroke(2));
			g.drawRoundRect((int) x, (int) y, w, h, 10, 10);

			g.setColor(new Color(255, 255, 255, 50));
			for (int i = 5; i < w; i += 15) {
				g.drawLine((int) x + i, (int) y + 5, (int) x + i, (int) y + h - 5);
			}
			g.setColor(Color.WHITE);
			g.drawString(hz ? "↔" : "↕", (int) x + w / 2 - 10, (int) y + h / 2 + 8);

		} else {
			g.setColor(new Color(255, 80, 80, 100));
			g.setStroke(new BasicStroke(2));
			g.drawRoundRect((int) x, (int) y, w, h, 10, 10);

			g.setColor(new Color(200, 200, 200, 150));
			g.fillOval((int) x + 5, (int) y + 5, 4, 4);
			g.fillOval((int) x + w - 9, (int) y + 5, 4, 4);
			g.fillOval((int) x + 5, (int) y + h - 9, 4, 4);
			g.fillOval((int) x + w - 9, (int) y + h - 9, 4, 4);
		}
	}
}