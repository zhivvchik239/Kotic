import java.awt.Color;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Random;

public class Gen {
	public static void gen(int l, Game g) {
		Random r = new Random();
		g.os.clear();
		g.ms.clear();
		g.rs.clear();
		if (l == 1) {
			gs(g, r, l);
			aw(g, r);
		} else if (l == 2) {
			gm(g, r);
			aw(g, r);
		} else if (l == 3) {
			gp(g, r);
		} else if (l == 4) {
			gd(g, r);
		} else {
			gs(g, r, l);
		}
	}

	static void aw(Game g, Random r) {
		double[] sv = new double[g.ms.size()];
		for (int i = 0; i < g.ms.size(); i++)
			sv[i] = g.ms.get(i).a;

		Splitter spr = null;
		double svA = 0;
		int svK = 0;
		for (Obj o : g.os) {
			if (o instanceof Splitter) {
				spr = (Splitter) o;
				svA = spr.a;
				svK = spr.k;
				break;
			}
		}

		for (Mirror m : g.ms) {
			m.a = m.sa;
			m.up();
		}
		if (spr != null) {
			spr.a = spr.sa;
			spr.up();
			spr.k = 0;
		}
		g.cl();
		if (!g.hr && spr != null) {
			spr.k = 1;
			g.cl();
		}

		ArrayList<Segment> pth = new ArrayList<>(g.mp);

		for (int i = 0; i < g.ms.size(); i++) {
			g.ms.get(i).a = sv[i];
			g.ms.get(i).up();
		}
		if (spr != null) {
			spr.a = svA;
			spr.k = svK;
			spr.up();
		}
		g.cl();

		int target = 1 + r.nextInt(3);
		int add = 0;
		int[][] quad = { { 20, 20 }, { 400, 20 }, { 20, 290 }, { 400, 290 } };
		int[] perm = { 0, 1, 2, 3 };
		for (int i = 0; i < 4; i++) {
			int j = r.nextInt(4);
			int tmp = perm[i];
			perm[i] = perm[j];
			perm[j] = tmp;
		}

		for (int qi = 0; qi < 4 && add < target; qi++) {
			int qx = quad[perm[qi]][0];
			int qy = quad[perm[qi]][1];
			int qw = 380, qh = 270;
			for (int t = 0; t < 3000 && add < target; t++) {
				int sw = 25 + r.nextInt(50);
				int sh = 25 + r.nextInt(50);
				int wx = qx + r.nextInt(qw - sw);
				int wy = qy + r.nextInt(qh - sh);
				if (wx < 20 || wx + sw > 780 || wy < 20 || wy + sh > 560)
					continue;
				Wall w = new Wall(wx, wy, sw, sh);
				if (!fr(g, w))
					continue;
				Rectangle wr = Game.bb(w);
				boolean hp = false;
				for (Segment s : pth)
					if (s.l.intersects(wr)) {
						hp = true;
						break;
					}
				if (hp)
					continue;
				g.os.add(w);
				add++;
				break;
			}
		}

		for (int t = 0; t < 20000 && add < target; t++) {
			int sw = 20 + r.nextInt(40);
			int sh = 20 + r.nextInt(40);
			int wx = 20 + r.nextInt(760 - sw);
			int wy = 20 + r.nextInt(560 - sh);
			Wall w = new Wall(wx, wy, sw, sh);
			if (!fr(g, w))
				continue;
			Rectangle wr = Game.bb(w);
			boolean hp = false;
			for (Segment s : pth)
				if (s.l.intersects(wr)) {
					hp = true;
					break;
				}
			if (hp)
				continue;
			g.os.add(w);
			add++;
		}
	}

	static boolean fr(Game g, Obj o) {
		Rectangle nr = Game.bb(o);
		if (nr.x < 10 || nr.x + nr.width > 790 || nr.y < 10 || nr.y + nr.height > 590)
			return false;
		if (nr.intersects(g.sx - 30, g.sy - 30, 60, 60))
			return false;
		for (Receiver r : g.rs)
			if (nr.intersects((int) r.x - 20, (int) r.y - 20, r.w + 40, r.h + 40))
				return false;
		for (Obj o2 : g.os) {
			Rectangle r2 = Game.bb(o2);
			if (r2 != null && nr.intersects(r2))
				return false;
		}
		return true;
	}

	static boolean mm(Game g) {
		g.cl();
		if (g.hr)
			return false;
		for (Mirror m : g.ms) {
			if (!m.fx && !m.rt) {
				double oa = m.a;
				m.a = m.sa;
				m.up();
				g.cl();
				if (g.hr) {
					m.a = oa;
					m.up();
					return false;
				}
				m.a = oa;
				m.up();
			}
		}
		for (Obj o : g.os) {
			if (o instanceof Splitter) {
				Splitter s = (Splitter) o;
				double oa = s.a;
				int ok = s.k;
				s.a = s.sa;
				s.up();
				for (int i = 0; i <= 1; i++) {
					s.k = i;
					g.cl();
					if (g.hr) {
						s.a = oa;
						s.k = ok;
						s.up();
						return false;
					}
				}
				s.a = oa;
				s.k = ok;
				s.up();
			}
		}
		return true;
	}

	// НОВЫЙ 5 УРОВЕНЬ (Алмаз)
	static void gd(Game g, Random r) {
		g.os.clear();
		g.ms.clear();
		g.rs.clear();
		g.sx = 100;
		g.sy = 300;
		g.rs.add(new Receiver(650, 100, Color.RED));
		g.rs.add(new Receiver(650, 500, Color.RED));

		g.os.add(new Diamond(250, 300));

		Mirror m1 = new Mirror(250, 150, 100, 0, false);
		m1.sa = -Math.PI / 4;
		m1.a = Math.PI / 2;
		m1.up();
		g.ms.add(m1);
		g.os.add(m1);

		Mirror m2 = new Mirror(250, 450, 100, 0, false);
		m2.sa = Math.PI / 4;
		m2.a = -Math.PI / 2;
		m2.up();
		g.ms.add(m2);
		g.os.add(m2);

		Wall w1 = new Wall(450, 50, 60, 120);
		w1.mv = true;
		w1.hz = true;
		w1.am = 100;
		w1.sp = 1.5;
		w1.ph = r.nextDouble() * Math.PI * 2;
		g.os.add(w1);

		Wall w2 = new Wall(450, 430, 60, 120);
		w2.ex = true;
		g.os.add(w2);

		g.cl();
	}

	static void gp(Game g, Random r) {
		g.os.clear();
		g.ms.clear();
		g.rs.clear();
		g.sx = 100;
		g.sy = 300;
		boolean tp = r.nextBoolean();
		if (tp) {
			g.rs.add(new Receiver(700, 100, Color.RED));
			g.rs.add(new Receiver(700, 300, Color.GREEN));
			g.rs.add(new Receiver(700, 500, Color.BLUE));
		} else {
			g.rs.add(new Receiver(700, 100, Color.BLUE));
			g.rs.add(new Receiver(700, 300, Color.GREEN));
			g.rs.add(new Receiver(700, 500, Color.RED));
		}
		g.os.add(new Prism(300, 300));
		double ry = 215.5, by = 384.5, ra = -0.4, ba = 0.4;
		double rty = tp ? 100 : 500, bty = tp ? 500 : 100;
		double rs = (ra + Math.atan2(rty - ry, 700 - 500)) / 2;
		double bs = (ba + Math.atan2(bty - by, 700 - 500)) / 2;
		boolean rr = r.nextBoolean();
		if (rr) {
			Mirror f = new Mirror(500, ry, 100, rs, false);
			f.fr = true;
			f.hc = Color.RED;
			f.sa = rs;
			f.a = rs + (r.nextBoolean() ? Math.PI / 2 : -Math.PI / 2);
			f.up();
			g.ms.add(f);
			g.os.add(f);
			Mirror rot = new Mirror(500, by, 100, bs, false);
			rot.rt = true;
			rot.hc = Color.BLUE;
			rot.rs = 0.008 + r.nextDouble() * 0.010;
			rot.sa = bs;
			rot.a = r.nextDouble() * Math.PI * 2;
			rot.up();
			g.ms.add(rot);
			g.os.add(rot);
		} else {
			Mirror rot = new Mirror(500, ry, 100, rs, false);
			rot.rt = true;
			rot.hc = Color.RED;
			rot.rs = 0.008 + r.nextDouble() * 0.010;
			rot.sa = rs;
			rot.a = r.nextDouble() * Math.PI * 2;
			rot.up();
			g.ms.add(rot);
			g.os.add(rot);
			Mirror f = new Mirror(500, by, 100, bs, false);
			f.fr = true;
			f.hc = Color.BLUE;
			f.sa = bs;
			f.a = bs + (r.nextBoolean() ? Math.PI / 2 : -Math.PI / 2);
			f.up();
			g.ms.add(f);
			g.os.add(f);
		}
		g.cl();
	}

	static void gm(Game g, Random r) {
		boolean ok = false;
		int at = 0;
		while (!ok && at < 300) {
			at++;
			g.os.clear();
			g.ms.clear();
			g.rs.clear();
			double sx = 100, sy = 200 + r.nextInt(200);
			double m1x = 220 + r.nextInt(60), m1y = 150 + r.nextInt(250);
			double spx = 360 + r.nextInt(60), spy = 150 + r.nextInt(250);
			double mxx = 500 + r.nextInt(60), mxy = 150 + r.nextInt(250);
			double m2x = 640 + r.nextInt(40), m2y = 150 + r.nextInt(250);
			double rx = 710, ry = 100 + r.nextInt(350);
			g.sx = (int) sx;
			g.sy = (int) sy;
			g.rs.add(new Receiver(rx, ry, Color.ORANGE));
			double a1 = (Math.atan2(m1y - sy, m1x - sx) + Math.atan2(spy - m1y, spx - m1x)) / 2.0;
			double a2 = (Math.atan2(m2y - mxy, m2x - mxx) + Math.atan2(ry - m2y, rx - m2x)) / 2.0;
			double a3 = (Math.atan2(spy - m1y, spx - m1x) + Math.atan2(mxy - spy, mxx - spx)) / 2.0;
			Mirror m1 = new Mirror(m1x, m1y, 100, a1, false);
			m1.sa = a1;
			m1.a += (r.nextDouble() - 0.5) * Math.PI;
			m1.up();
			if (!fr(g, m1))
				continue;
			g.ms.add(m1);
			g.os.add(m1);
			Splitter sp = new Splitter(spx, spy, 100, a3);
			sp.a += (r.nextDouble() - 0.5) * Math.PI;
			sp.up();
			if (!fr(g, sp))
				continue;
			g.os.add(sp);
			Mixer mx = new Mixer(mxx, mxy);
			if (!fr(g, mx))
				continue;
			g.os.add(mx);
			Mirror m2 = new Mirror(m2x, m2y, 100, a2, false);
			m2.sa = a2;
			m2.a += (r.nextDouble() - 0.5) * Math.PI;
			m2.up();
			if (!fr(g, m2))
				continue;
			g.ms.add(m2);
			g.os.add(m2);
			for (Mirror m : g.ms)
				if (!m.fx) {
					m.a = m.sa;
					m.up();
				}
			sp.a = sp.sa;
			sp.up();
			boolean sl = false;
			sp.k = 0;
			g.cl();
			if (g.hr)
				sl = true;
			sp.k = 1;
			g.cl();
			if (g.hr)
				sl = true;
			if (sl) {
				boolean sc = false;
				int sa = 0;
				while (!sc && sa < 100) {
					sa++;
					for (Mirror m : g.ms)
						if (!m.fx) {
							m.a = m.sa + (r.nextDouble() - 0.5) * Math.PI;
							m.up();
						}
					sp.a = sp.sa + (r.nextDouble() - 0.5) * Math.PI;
					sp.up();
					sp.k = 1;
					if (mm(g))
						sc = true;
				}
				if (sc)
					ok = true;
			}
		}
		g.cl();
	}

	static void gs(Game g, Random r, int l) {
		boolean ok = false;
		int at = 0;
		while (!ok && at < 300) {
			at++;
			g.os.clear();
			g.ms.clear();
			g.rs.clear();
			g.sx = 100;
			g.sy = 400 + r.nextInt(100);
			double rx = 650 + r.nextInt(50), ry = 100 + r.nextInt(100);
			g.rs.add(new Receiver(rx, ry, Color.RED));
			double tx = rx + 30, ty = ry + 30;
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
				if (px < 150)
					px = 150;
				if (px > 650)
					px = 650;
				double py = (i == 1) ? g.sy : ((i % 2 == 0) ? (150 + r.nextInt(100)) : (350 + r.nextInt(100)));
				if (py < 100)
					py = 100;
				if (py > 500)
					py = 500;
				p.add(new double[] { px, py });
			}
			p.add(new double[] { tx, ty });
			ArrayList<Double> ag = new ArrayList<>();
			for (int i = 0; i < b; i++) {
				double[] p1 = p.get(i), p2 = p.get(i + 1), p3 = p.get(i + 2);
				ag.add((Math.atan2(p2[1] - p1[1], p2[0] - p1[0]) + Math.atan2(p3[1] - p2[1], p3[0] - p2[0])) / 2.0);
			}
			int fix = 1 + r.nextInt(b - 1);
			boolean vp = true;
			for (int i = 0; i < b; i++) {
				Mirror m = new Mirror(p.get(i + 1)[0], p.get(i + 1)[1], 100, ag.get(i), i == fix);
				m.sa = ag.get(i);
				if (!fr(g, m)) {
					vp = false;
					break;
				}
				g.ms.add(m);
				g.os.add(m);
			}
			if (!vp)
				continue;
			for (Mirror m : g.ms)
				if (!m.fx) {
					m.a += (r.nextDouble() - 0.5) * (Math.PI / 1.5);
					m.up();
				}
			g.cl();
			if (g.hr) {
				boolean sc = false;
				int sa = 0;
				while (!sc && sa < 100) {
					sa++;
					for (Mirror m : g.ms)
						if (!m.fx) {
							m.a = m.sa + (r.nextDouble() - 0.5) * Math.PI;
							m.up();
						}
					if (mm(g))
						sc = true;
				}
				if (sc)
					ok = true;
			}
		}
		g.cl();
	}
}