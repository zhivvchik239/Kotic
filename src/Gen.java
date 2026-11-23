import java.awt.Rectangle;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.Random;

public class Gen {
	public static void gen(int lvl, Game g) {
		Random r = new Random();
		boolean ok = false;
		int tr = 0;

		while (!ok && tr < 3000) {
			tr++;
			g.objs.clear();
			g.mirs.clear();

			g.sx = 60 + r.nextInt(100);
			g.sy = 400 + r.nextInt(150);
			g.recX = 600 + r.nextInt(100);
			g.recY = 50 + r.nextInt(150);

			double tx = g.recX + 30;
			double ty = g.recY + 30;

			int b = 3 + r.nextInt(2);
			ArrayList<double[]> p = new ArrayList<>();
			p.add(new double[] { g.sx, g.sy });

			double st = (tx - g.sx) / (b + 1);

			for (int i = 1; i <= b; i++) {
				double px = g.sx + st * i + (r.nextDouble() - 0.5) * 30;
				if (i > 1 && px <= p.get(i - 1)[0] + 80)
					px = p.get(i - 1)[0] + 80;
				if (i == b && px > tx - 80)
					px = tx - 80;

				double py;
				if (i == 1)
					py = g.sy;
				else
					py = (i % 2 == 0) ? (100 + r.nextInt(150)) : (400 + r.nextInt(150));

				p.add(new double[] { px, py });
			}
			p.add(new double[] { tx, ty });

			ArrayList<Double> angs = new ArrayList<>();
			for (int i = 0; i < b; i++) {
				double[] pr = p.get(i);
				double[] cu = p.get(i + 1);
				double[] nx = p.get(i + 2);
				double in = Math.atan2(cu[1] - pr[1], cu[0] - pr[0]);
				double out = Math.atan2(nx[1] - cu[1], nx[0] - cu[0]);
				angs.add((in + out) / 2.0);
			}

			int mf = b - 2;
			int fc = r.nextInt(mf + 1);
			ArrayList<Integer> fi = new ArrayList<>();

			while (fi.size() < fc) {
				int idx = r.nextInt(b);
				if (!fi.contains(idx))
					fi.add(idx);
			}

			for (int i = 0; i < b; i++) {
				boolean isF = fi.contains(i);
				Game.Mir m = g.new Mir(p.get(i + 1)[0], p.get(i + 1)[1], 100, angs.get(i), isF);
				m.solA = angs.get(i);
				g.mirs.add(m);
				g.objs.add(m);
			}

			g.calc();
			if (!g.hitRec)
				continue;

			for (Game.Mir m : g.mirs) {
				if (!m.isF) {
					m.ang += (r.nextDouble() - 0.5) * (Math.PI / 1.5);
					m.updateCoords();
				}
			}

			g.calc();
			if (g.hitRec)
				continue;

			boolean easy = false;
			for (Game.Mir m : g.mirs) {
				if (m.isF)
					continue;
				double oa = m.ang;
				for (int a = 0; a < 360; a++) {
					m.ang = Math.toRadians(a);
					m.updateCoords();
					g.calc();
					if (g.hitRec) {
						easy = true;
						break;
					}
				}
				m.ang = oa;
				m.updateCoords();
				if (easy)
					break;
			}
			if (easy)
				continue;

			int rw = 1 + r.nextInt(1 + lvl);
			int wp = 0, wa = 0;
			while (wp < rw && wa < 100) {
				wa++;
				int ww = 30 + r.nextInt(30);
				int wh = 30 + r.nextInt(30);
				int wx = 150 + r.nextInt(450);
				int wy = 50 + r.nextInt(450);

				if (free(g, wx, wy, ww, wh, p)) {
					g.addWall(wx, wy, ww, wh);
					wp++;
				}
			}

			int d = 1 + r.nextInt(lvl + 1);
			int pl = 0, da = 0;
			while (pl < d && da < 100) {
				da++;
				double mx = 120 + r.nextInt(550);
				double my = 50 + r.nextInt(450);

				if (free(g, (int) mx - 40, (int) my - 40, 80, 80, p)) {
					g.addMirror(mx, my, 100, r.nextDouble() * Math.PI, false);
					pl++;
				}
			}
			ok = true;
		}

		if (!ok) {
			g.addMirror(300, 500, 100, -Math.PI / 4, false);
			g.addMirror(500, 300, 100, Math.PI / 4, false);
		}
		g.calc();
	}

	private static boolean free(Game g, int x, int y, int w, int h, ArrayList<double[]> p) {
		Rectangle rect = new Rectangle(x - 15, y - 15, w + 30, h + 30);

		if (rect.intersects(g.sx - 40, g.sy - 40, 80, 80))
			return false;
		if (rect.intersects(g.recX - 40, g.recY - 40, 80, 80))
			return false;

		for (Game.Obj o : g.objs) {
			if (o instanceof Game.W) {
				Game.W wl = (Game.W) o;
				if (rect.intersects(wl.x - 10, wl.y - 10, wl.w + 20, wl.h + 20))
					return false;
			} else if (o instanceof Game.Mir) {
				if (rect.intersects(o.x - 60, o.y - 60, 120, 120))
					return false;
			}
		}

		for (int j = 0; j < p.size() - 1; j++) {
			Line2D.Double seg = new Line2D.Double(p.get(j)[0], p.get(j)[1], p.get(j + 1)[0], p.get(j + 1)[1]);
			if (seg.intersects(rect))
				return false;
		}
		return true;
	}
}