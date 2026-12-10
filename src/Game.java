import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Line2D;
import java.util.*;

public class Game extends JPanel implements ActionListener {
	abstract class Obj {
		double x, y;

		abstract double getT(double rx, double ry, double dx, double dy);

		abstract void draw(Graphics2D g);
	}

	public static Rectangle bb(Obj o) {
		if (o instanceof Mirror) {
			Mirror m = (Mirror) o;
			int a1 = (int) Math.min(m.x1, m.x2) - 5, b1 = (int) Math.max(m.x1, m.x2) + 5;
			int c1 = (int) Math.min(m.y1, m.y2) - 5, d1 = (int) Math.max(m.y1, m.y2) + 5;
			return new Rectangle(a1, c1, b1 - a1, d1 - c1);
		} else if (o instanceof Wall) {
			Wall w = (Wall) o;
			return new Rectangle((int) w.x, (int) w.y, w.w, w.h);
		} else if (o instanceof Diamond) {
			Diamond dd = (Diamond) o;
			return new Rectangle((int) dd.x - 28, (int) dd.y - 28, 56, 56);
		} else if (o instanceof Prism) {
			Prism p = (Prism) o;
			return new Rectangle((int) p.x - 20, (int) p.y - 20, 40, 40);
		} else if (o instanceof Splitter) {
			Splitter s = (Splitter) o;
			int a1 = (int) Math.min(s.x1, s.x2) - 5, b1 = (int) Math.max(s.x1, s.x2) + 5;
			int c1 = (int) Math.min(s.y1, s.y2) - 5, d1 = (int) Math.max(s.y1, s.y2) + 5;
			return new Rectangle(a1, c1, b1 - a1, d1 - c1);
		} else if (o instanceof Mixer) {
			Mixer m = (Mixer) o;
			return new Rectangle((int) m.x - 24, (int) m.y - 24, 48, 48);
		}
		return new Rectangle((int) o.x - 10, (int) o.y - 10, 20, 20);
	}

	class Mirror extends Obj {
		double ln, a, sa, x1, y1, x2, y2;
		boolean fx, fr, rt;
		double rs = 0;
		Color hc = null;

		Mirror(double cx, double cy, double l, double aa, boolean f) {
			x = cx;
			y = cy;
			ln = l;
			a = aa;
			sa = aa;
			fx = f;
			up();
		}

		void up() {
			x1 = x - (ln / 2) * Math.cos(a);
			y1 = y - (ln / 2) * Math.sin(a);
			x2 = x + (ln / 2) * Math.cos(a);
			y2 = y + (ln / 2) * Math.sin(a);
		}

		@Override
		double getT(double rx, double ry, double dx, double dy) {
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
		void draw(Graphics2D g) {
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

	class Wall extends Obj {
		int w, h;
		boolean ex, mv;
		double bx, by;
		boolean hz = true;
		double am = 80, sp = 0.03, ph = 0;

		Wall(int x, int y, int w, int h) {
			this.x = x;
			this.y = y;
			this.bx = x;
			this.by = y;
			this.w = w;
			this.h = h;
		}

		void up(double t) {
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
		double getT(double rx, double ry, double dx, double dy) {
			return tr(rx, ry, dx, dy, new Rectangle((int) x, (int) y, w, h));
		}

		@Override
		void draw(Graphics2D g) {
			if (ex)
				g.setColor(new Color(120, 50, 20));
			else if (mv)
				g.setColor(new Color(60, 80, 120));
			else
				g.setColor(new Color(70, 70, 90));
			g.fillRoundRect((int) x, (int) y, w, h, 10, 10);

			if (ex) {
				g.setColor(new Color(255, 180, 50, 220));
				g.setStroke(new BasicStroke(3));
				g.drawRoundRect((int) x, (int) y, w, h, 10, 10);
				g.setColor(new Color(255, 220, 100, 180));
				g.setStroke(new BasicStroke(2));
				g.drawLine((int) x + 5, (int) y + h / 2, (int) x + w - 5, (int) y + h / 2);
				for (int i = 0; i < 3; i++)
					g.fillOval((int) x + 15 + i * 15 - 3, (int) y + h / 2 - 3, 6, 6);
			} else if (mv) {
				g.setColor(new Color(150, 200, 255, 220));
				g.setStroke(new BasicStroke(2));
				g.drawRoundRect((int) x, (int) y, w, h, 10, 10);
				g.drawString(hz ? "↔" : "↕", (int) x + w / 2 - 10, (int) y + h / 2 + 8);
			} else {
				g.setColor(new Color(255, 80, 80, 200));
				g.setStroke(new BasicStroke(3));
				g.drawRoundRect((int) x, (int) y, w, h, 10, 10);
				g.setColor(new Color(255, 80, 80, 80));
				g.drawLine((int) x + 5, (int) y + 5, (int) x + w - 5, (int) y + h - 5);
				g.drawLine((int) x + w - 5, (int) y + 5, (int) x + 5, (int) y + h - 5);
			}
		}
	}

	class Splitter extends Obj {
		double ln, a, sa, x1, y1, x2, y2;
		int k = 1;
		double gl = 0;

		Splitter(double cx, double cy, double l, double aa) {
			x = cx;
			y = cy;
			ln = l;
			a = aa;
			sa = aa;
			up();
		}

		void up() {
			x1 = x - (ln / 2) * Math.cos(a);
			y1 = y - (ln / 2) * Math.sin(a);
			x2 = x + (ln / 2) * Math.cos(a);
			y2 = y + (ln / 2) * Math.sin(a);
		}

		@Override
		double getT(double rx, double ry, double dx, double dy) {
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
		void draw(Graphics2D g) {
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

	class Mixer extends Obj {
		int r = 24;
		double gl = 0;
		Color c;

		Mixer(double cx, double cy) {
			x = cx;
			y = cy;
			Color[] cs = { new Color(255, 100, 255), new Color(100, 255, 100), new Color(100, 100, 255),
					new Color(255, 255, 100), new Color(100, 255, 255) };
			c = cs[(int) (Math.random() * cs.length)];
		}

		@Override
		double getT(double rx, double ry, double dx, double dy) {
			return gc(rx, ry, dx, dy, x, y, r);
		}

		@Override
		void draw(Graphics2D g) {
			if (gl > 0) {
				g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (gl * 100)));
				g.fillOval((int) (x - r - 15), (int) (y - r - 15), (r + 15) * 2, (r + 15) * 2);
			}
			g.setColor(new Color(30, 30, 45));
			g.fillOval((int) (x - r), (int) (y - r), r * 2, r * 2);
			g.setColor(c);
			g.setStroke(new BasicStroke(4));
			g.drawOval((int) (x - r), (int) (y - r), r * 2, r * 2);
			g.setColor(Color.WHITE);
			g.setStroke(new BasicStroke(2));
			g.drawLine((int) x - 10, (int) y, (int) x + 10, (int) y);
			g.drawLine((int) x, (int) y - 10, (int) x, (int) y + 10);
			g.fillOval((int) x - 4, (int) y - 4, 8, 8);
		}
	}

	class Prism extends Obj {
		int r = 20;

		Prism(double cx, double cy) {
			x = cx;
			y = cy;
		}

		@Override
		double getT(double rx, double ry, double dx, double dy) {
			return gc(rx, ry, dx, dy, x, y, r);
		}

		@Override
		void draw(Graphics2D g) {
			int[] px = { (int) x, (int) (x - r), (int) (x + r) };
			int[] py = { (int) (y - r), (int) (y + r), (int) (y + r) };
			g.setColor(new Color(200, 200, 255, 200));
			g.fillPolygon(px, py, 3);
			g.setColor(Color.WHITE);
			g.setStroke(new BasicStroke(2));
			g.drawPolygon(px, py, 3);
			g.fillOval((int) x - 4, (int) y - 4, 8, 8);
		}
	}

	class Diamond extends Obj {
		int r = 25;
		double gl = 0;

		Diamond(double cx, double cy) {
			x = cx;
			y = cy;
		}

		@Override
		double getT(double rx, double ry, double dx, double dy) {
			return gc(rx, ry, dx, dy, x, y, r);
		}

		@Override
		void draw(Graphics2D g) {
			if (gl > 0) {
				g.setColor(new Color(100, 255, 200, (int) (gl * 150)));
				g.fillOval((int) x - 45, (int) y - 45, 90, 90);
			}
			int[] px = { (int) x, (int) (x + r), (int) x, (int) (x - r) };
			int[] py = { (int) (y - r), (int) y, (int) (y + r), (int) y };
			g.setColor(new Color(100, 255, 200, 220));
			g.fillPolygon(px, py, 4);
			g.setColor(Color.WHITE);
			g.setStroke(new BasicStroke(2));
			g.drawPolygon(px, py, 4);
			g.setColor(new Color(255, 255, 255, 120));
			g.drawLine((int) x, (int) (y - r + 6), (int) x, (int) (y + r - 6));
			g.drawLine((int) (x - r + 6), (int) y, (int) (x + r - 6), (int) y);
			g.setColor(Color.WHITE);
			g.fillOval((int) x - 4, (int) y - 4, 8, 8);
		}
	}

	class Receiver {
		double x, y;
		int w = 60, h = 60;
		Color c;
		boolean hit = false;

		Receiver(double x, double y, Color c) {
			this.x = x;
			this.y = y;
			this.c = c;
		}

		void draw(Graphics2D g) {
			int cx = (int) x + w / 2, cy = (int) y + h / 2;
			g.setColor(new Color(30, 30, 40));
			g.fillRoundRect((int) x, (int) y, w, h, 10, 10);
			g.setColor(c);
			g.setStroke(new BasicStroke(3));
			g.drawOval(cx - 20, cy - 20, 40, 40);
			g.setColor(hit ? Color.WHITE : new Color(50, 50, 70));
			g.fillOval(cx - 10, cy - 10, 20, 20);
		}
	}

	class Ray {
		double x, y, dx, dy;
		Color c;
		int wr;
		boolean wn, mn;

		Ray(double x, double y, double dx, double dy, Color c, int wr, boolean wn, boolean mn) {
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

	class Segment {
		Line2D.Double l;
		Color c;
		boolean mn;

		Segment(Line2D.Double l, Color c, boolean mn) {
			this.l = l;
			this.c = c;
			this.mn = mn;
		}
	}

	ArrayList<Obj> os = new ArrayList<>();
	ArrayList<Mirror> ms = new ArrayList<>();
	ArrayList<Receiver> rs = new ArrayList<>();
	ArrayList<Segment> pt = new ArrayList<>();
	ArrayList<Segment> mp = new ArrayList<>();
	ArrayList<Wall> ew = new ArrayList<>();

	boolean hr = false, hs = false;
	int sx = 100, sy = 500;
	boolean d = false, sh = false, wn = false, ov = false;
	int l, lv = 3, tm = 90;
	int tn = 0;
	double at = 0;
	javax.swing.Timer st, an;

	Obj ao = null;
	double da, dx2, dy2;
	int cs = 0;
	double sd = 0, wa = 0;
	float fd = 0f;
	int sk = 0;
	int mx = -1, my = -1;

	public Game(int ll) {
		l = ll;
		GameProgress.load();
		setBackground(new Color(15, 15, 25));
		setFocusable(true);
		ld();

		addMouseListener(new MouseAdapter() {
			public void mousePressed(MouseEvent e) {
				if (wn || ov)
					return;
				int x = e.getX(), y = e.getY();
				for (Obj o : os) {
					if (o instanceof Splitter) {
						Splitter s = (Splitter) o;
						if (Math.hypot(x - s.x, y - s.y) < 25) {
							s.k = 1 - s.k;
							tn++;
							rst();
							Sound.play("click");
							return;
						}
					}
				}
				if (sh || d)
					return;
				for (Mirror m : ms) {
					double dc = Math.hypot(x - m.x, y - m.y);
					double d1 = Math.hypot(x - m.x1, y - m.y1);
					double d2 = Math.hypot(x - m.x2, y - m.y2);
					if (dc < 25 || Math.min(d1, d2) < 30) {
						if (m.fx || m.rt) {
							sk = 10;
							Sound.play("click");
							return;
						}
						if (m.fr) {
							m.a += Math.PI / 2;
							m.up();
							m.fr = false;
							m.fx = true;
							Sound.play("boom");
							tn++;
							rst();
							return;
						}
						if (dc < 25) {
							m.a += Math.PI / 2;
							m.up();
							if (cc(m)) {
								m.a -= Math.PI / 2;
								m.up();
							} else
								tn++;
							rst();
							Sound.play("click");
							return;
						}
						if (Math.min(d1, d2) < 30) {
							ao = m;
							da = Math.atan2(y - m.y, x - m.x);
							return;
						}
					}
				}
			}

			public void mouseReleased(MouseEvent e) {
				ao = null;
			}
		});

		addMouseMotionListener(new MouseMotionAdapter() {
			public void mouseMoved(MouseEvent e) {
				mx = e.getX();
				my = e.getY();
			}

			public void mouseDragged(MouseEvent e) {
				mx = e.getX();
				my = e.getY();
				if (wn || ov || ao == null)
					return;
				double aa = Math.atan2(e.getY() - ao.y, e.getX() - ao.x);
				if (ao instanceof Mirror) {
					Mirror m = (Mirror) ao;
					double oa = m.a;
					m.a += (aa - da);
					m.up();
					if (cc(m)) {
						m.a = oa;
						m.up();
					} else {
						da = aa;
						rst();
					}
				} else if (ao instanceof Splitter) {
					Splitter s = (Splitter) ao;
					double oa = s.a;
					s.a += (aa - da);
					s.up();
					if (cc(s)) {
						s.a = oa;
						s.up();
					} else {
						da = aa;
						rst();
					}
				}
			}
		});

		addKeyListener(new KeyAdapter() {
			public void keyPressed(KeyEvent e) {
				if (ov || wn) {
					if (e.getKeyCode() == KeyEvent.VK_SPACE) {
						JFrame f = (JFrame) SwingUtilities.getWindowAncestor(Game.this);
						if (f != null)
							f.dispose();
						new LevelSelect();
					}
					if (e.getKeyCode() == KeyEvent.VK_R && ov) {
						lv = 3;
						tm = 90;
						ov = false;
						ld();
						st.start();
						rst();
					}
					return;
				}
				if (e.getKeyCode() == KeyEvent.VK_H && l > 0 && !wn && !sh && !d) {
					for (Mirror m : ms)
						if (!m.fx && !m.rt) {
							m.a = m.sa;
							m.up();
						}
					for (Obj o : os)
						if (o instanceof Splitter) {
							Splitter s = (Splitter) o;
							s.a = s.sa;
							s.up();
							s.k = 0;
						}
					tn = 0;
					rst();
					Sound.play("click");
				}
				if (e.getKeyCode() == KeyEvent.VK_D && !wn && !sh && !d) {
					d = true;
					cs = 0;
					sd = 0;
					repaint();
					Sound.play("dart");
				}
				if (e.getKeyCode() == KeyEvent.VK_SPACE && !wn && !sh && !d) {
					cl();
					sh = true;
					lv--;
					if (hr) {
						wn = true;
						st.stop();
						if (GameProgress.lv < l + 2) {
							GameProgress.lv = l + 2;
							GameProgress.save();
						}
						Sound.play("boom");
					} else {
						if (!ew.isEmpty()) {
							for (Wall w : ew)
								os.remove(w);
							ew.clear();
							Sound.play("boom");
						} else
							Sound.play("laser");
						if (lv <= 0) {
							ov = true;
							sk = 30;
							st.stop();
						} else {
							javax.swing.Timer tt = new javax.swing.Timer(1000, ev -> {
								sh = false;
								rst();
							});
							tt.setRepeats(false);
							tt.start();
						}
					}
					repaint();
				}
			}
		});

		an = new javax.swing.Timer(16, this);
		an.start();
		if (l > 0) {
			st = new javax.swing.Timer(1000, ev -> {
				if (!wn && !ov && !sh && !d) {
					tm--;
					if (tm <= 0) {
						tm = 0;
						ov = true;
						st.stop();
					}
					repaint();
				}
			});
			st.start();
		} else
			st = new javax.swing.Timer(1000, ev -> {
			});
		rst();
	}

	void ld() {
		os.clear();
		ms.clear();
		rs.clear();
		ew.clear();
		tn = 0;
		fd = 0f;
		at = 0;
		if (l == 0) {
			sx = 100;
			sy = 500;
			rs.add(new Receiver(650, 350, Color.RED));
			amr(250, 500, 100, -Math.PI / 4, false);
			amr(250, 200, 100, Math.PI / 4, false);
			amr(500, 200, 100, -Math.PI / 4, false);
			amr(500, 350, 100, Math.PI / 4, false);
			for (Mirror m : ms) {
				m.a += Math.PI / 2;
				m.up();
			}
		} else
			Gen.gen(l, this);
	}

	void amr(double x, double y, double ll, double aa, boolean f) {
		Mirror m = new Mirror(x, y, ll, aa, f);
		ms.add(m);
		os.add(m);
	}

	boolean cc(Obj o) {
		Rectangle r = bb(o);
		if (r.x < 0 || r.x + r.width > getWidth() || r.y < 0 || r.y + r.height > getHeight())
			return true;
		for (Receiver r2 : rs)
			if (r.intersects((int) r2.x - 20, (int) r2.y - 20, r2.w + 40, r2.h + 40))
				return true;
		if (r.intersects(sx - 30, sy - 30, 60, 60))
			return true;
		for (Obj o2 : os) {
			if (o2 == o)
				continue;
			Rectangle r2 = bb(o2);
			if (r2 != null && r.intersects(r2))
				return true;
		}
		return false;
	}

	void cl() {
		pt.clear();
		mp.clear();
		ew.clear();
		hr = false;
		hs = false;
		for (Receiver r : rs)
			r.hit = false;
		Queue<Ray> q = new LinkedList<>();
		Color sc = (l == 3) ? Color.WHITE : Color.RED;
		q.add(new Ray(sx, sy, 1, 0, sc, 0, true, true));
		int cn = 0;
		for (Obj o : os) {
			if (o instanceof Mixer)
				((Mixer) o).gl = 0;
			if (o instanceof Splitter)
				((Splitter) o).gl = 0;
			if (o instanceof Diamond)
				((Diamond) o).gl = 0;
		}
		while (!q.isEmpty() && cn < 150) {
			Ray r = q.poll();
			cn++;
			double mt = Double.MAX_VALUE;
			Obj ht = null;
			boolean hS = false;
			Receiver hR = null;
			for (Receiver r2 : rs) {
				if (r2.hit)
					continue;
				double t = tr(r.x, r.y, r.dx, r.dy,
						new Rectangle((int) r2.x - 10, (int) r2.y - 10, r2.w + 20, r2.h + 20));
				if (t > 0 && t < mt) {
					boolean v = true;
					if (l >= 3 && r.c.getRGB() != r2.c.getRGB())
						v = false;
					if (v && r.wn) {
						mt = t;
						hR = r2;
					}
				}
			}
			boolean fp = (Math.abs(r.x - sx) < 1 && Math.abs(r.y - sy) < 1);
			double ts = tr(r.x, r.y, r.dx, r.dy, new Rectangle(sx - 15, sy - 15, 30, 30));
			if (!fp && ts > 0 && ts < mt) {
				mt = ts;
				hS = true;
				hR = null;
				ht = null;
			}
			for (Obj o : os) {
				double t = o.getT(r.x, r.y, r.dx, r.dy);
				if (t > 0 && t < mt) {
					mt = t;
					ht = o;
					hR = null;
					hS = false;
				}
			}
			if (mt == Double.MAX_VALUE) {
				if (r.wr >= 2 || l == 0) {
					pt.add(new Segment(new Line2D.Double(r.x, r.y, r.x + r.dx * 2000, r.y + r.dy * 2000), r.c, r.mn));
					break;
				}
				double tx = Double.MAX_VALUE, ty = Double.MAX_VALUE;
				if (r.dx > 0)
					tx = (800 - r.x) / r.dx;
				else if (r.dx < 0)
					tx = (0 - r.x) / r.dx;
				if (r.dy > 0)
					ty = (600 - r.y) / r.dy;
				else if (r.dy < 0)
					ty = (0 - r.y) / r.dy;
				double te = Math.min(Math.abs(tx), Math.abs(ty));
				if (te < 0 || te == Double.MAX_VALUE)
					te = 2000;
				double enx = r.x + r.dx * te, eny = r.y + r.dy * te;
				pt.add(new Segment(new Line2D.Double(r.x, r.y, enx, eny), r.c, r.mn));
				double nx = enx, ny = eny;
				if (enx <= 0.1)
					nx = 798;
				else if (enx >= 799.9)
					nx = 2;
				if (eny <= 0.1)
					ny = 598;
				else if (eny >= 599.9)
					ny = 2;
				q.add(new Ray(nx, ny, r.dx, r.dy, r.c, r.wr + 1, r.wn, r.mn));
				continue;
			}
			double hx = r.x + r.dx * mt, hy = r.y + r.dy * mt;
			if (hR != null) {
				hR.hit = true;
				pt.add(new Segment(new Line2D.Double(r.x, r.y, hx, hy), r.c, r.mn));
			} else if (hS) {
				pt.add(new Segment(new Line2D.Double(r.x, r.y, hx, hy), r.c, r.mn));
				hs = true;
				break;
			} else if (ht instanceof Mixer) {
				Mixer m = (Mixer) ht;
				m.gl = 1.0;
				pt.add(new Segment(new Line2D.Double(r.x, r.y, hx, hy), r.c, r.mn));
				double nx = hx + r.dx * 25, ny = hy + r.dy * 25;
				pt.add(new Segment(new Line2D.Double(hx, hy, nx, ny), m.c, r.mn));
				q.add(new Ray(nx, ny, r.dx, r.dy, m.c, r.wr, true, r.mn));
			} else if (ht instanceof Prism) {
				pt.add(new Segment(new Line2D.Double(r.x, r.y, hx, hy), r.c, r.mn));
				if (r.c.getRGB() == Color.WHITE.getRGB()) {
					double aa = Math.atan2(r.dy, r.dx);
					q.add(new Ray(hx, hy, Math.cos(aa - 0.4), Math.sin(aa - 0.4), Color.RED, r.wr, true, r.mn));
					q.add(new Ray(hx, hy, Math.cos(aa), Math.sin(aa), Color.GREEN, r.wr, true, r.mn));
					q.add(new Ray(hx, hy, Math.cos(aa + 0.4), Math.sin(aa + 0.4), Color.BLUE, r.wr, true, r.mn));
				} else
					q.add(new Ray(hx + r.dx * 2, hy + r.dy * 2, r.dx, r.dy, r.c, r.wr, r.wn, r.mn));
			} else if (ht instanceof Diamond) {
				Diamond dd = (Diamond) ht;
				dd.gl = 1.0;
				pt.add(new Segment(new Line2D.Double(r.x, r.y, dd.x, dd.y), r.c, r.mn));
				double px1 = -r.dy, py1 = r.dx, px2 = r.dy, py2 = -r.dx;
				double of = dd.r + 2;
				double ox1 = dd.x + px1 * of, oy1 = dd.y + py1 * of;
				double ox2 = dd.x + px2 * of, oy2 = dd.y + py2 * of;
				pt.add(new Segment(new Line2D.Double(dd.x, dd.y, ox1, oy1), r.c, r.mn));
				pt.add(new Segment(new Line2D.Double(dd.x, dd.y, ox2, oy2), r.c, r.mn));
				q.add(new Ray(ox1, oy1, px1, py1, r.c, r.wr, r.wn, r.mn));
				q.add(new Ray(ox2, oy2, px2, py2, r.c, r.wr, r.wn, r.mn));
			} else if (ht instanceof Mirror) {
				pt.add(new Segment(new Line2D.Double(r.x, r.y, hx, hy), r.c, r.mn));
				Mirror m = (Mirror) ht;
				double dt = r.dx * (m.x2 - m.x1) + r.dy * (m.y2 - m.y1);
				double mg = Math.hypot(m.x2 - m.x1, m.y2 - m.y1);
				if (Math.abs(dt) / mg > 0.99)
					break;
				double ddx = m.x2 - m.x1, ddy = m.y2 - m.y1;
				double l2 = ddx * ddx + ddy * ddy;
				double px = (dt / l2) * ddx, py = (dt / l2) * ddy;
				double ndx = 2 * px - r.dx, ndy = 2 * py - r.dy;
				q.add(new Ray(hx + ndx * 2.0, hy + ndy * 2.0, ndx, ndy, r.c, r.wr, r.wn, r.mn));
			} else if (ht instanceof Splitter) {
				Splitter s = (Splitter) ht;
				s.gl = 1.0;
				pt.add(new Segment(new Line2D.Double(r.x, r.y, hx, hy), r.c, r.mn));
				double dt = r.dx * (s.x2 - s.x1) + r.dy * (s.y2 - s.y1);
				double mg = Math.hypot(s.x2 - s.x1, s.y2 - s.y1);
				if (Math.abs(dt) / mg > 0.99)
					break;
				double ddx = s.x2 - s.x1, ddy = s.y2 - s.y1;
				double l2 = ddx * ddx + ddy * ddy;
				double px = (dt / l2) * ddx, py = (dt / l2) * ddy;
				double ndx = 2 * px - r.dx, ndy = 2 * py - r.dy;
				q.add(new Ray(hx + r.dx * 2.0, hy + r.dy * 2.0, r.dx, r.dy, r.c, r.wr, r.wn && (s.k == 0),
						r.mn && (s.k == 0)));
				q.add(new Ray(hx + ndx * 2.0, hy + ndy * 2.0, ndx, ndy, r.c, r.wr, r.wn && (s.k == 1),
						r.mn && (s.k == 1)));
			} else if (ht instanceof Wall) {
				Wall w = (Wall) ht;
				pt.add(new Segment(new Line2D.Double(r.x, r.y, hx, hy), r.c, r.mn));
				if (w.ex && !ew.contains(w))
					ew.add(w);
				break;
			}
		}
		hr = true;
		for (Receiver r : rs)
			if (!r.hit) {
				hr = false;
				break;
			}
		for (Segment s : pt)
			if (s.mn)
				mp.add(s);
	}

	void rst() {
		d = false;
		sh = false;
		wn = false;
		wa = 0;
		cl();
		repaint();
	}

	double gc(double rx, double ry, double dx, double dy, double cx, double cy, double r) {
		double ox = rx - cx, oy = ry - cy;
		double b = 2 * (dx * ox + dy * oy);
		double c = ox * ox + oy * oy - r * r;
		double dd = b * b - 4 * c;
		if (dd < 0)
			return -1;
		double t1 = (-b - Math.sqrt(dd)) / 2, t2 = (-b + Math.sqrt(dd)) / 2;
		if (t1 > 0.01)
			return t1;
		if (t2 > 0.01)
			return t2;
		return -1;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		boolean rp = false;
		at += 0.016;
		if (fd < 1.0f) {
			fd = Math.min(1.0f, fd + 0.05f);
			rp = true;
		}
		if (sk > 0) {
			sk--;
			rp = true;
		}
		for (Obj o : os)
			if (o instanceof Wall && ((Wall) o).mv) {
				((Wall) o).up(at);
				rp = true;
			}
		if (!sh && !d) {
			for (Obj o : os)
				if (o instanceof Mirror && ((Mirror) o).rt) {
					((Mirror) o).a += ((Mirror) o).rs;
					((Mirror) o).up();
					rp = true;
				}
		}
		for (Obj o : os) {
			if (o instanceof Mixer) {
				Mixer m = (Mixer) o;
				if (m.gl > 0) {
					m.gl -= 0.05;
					rp = true;
				}
			} else if (o instanceof Splitter) {
				Splitter s = (Splitter) o;
				if (s.gl > 0) {
					s.gl -= 0.05;
					rp = true;
				}
			} else if (o instanceof Diamond) {
				Diamond dd = (Diamond) o;
				if (dd.gl > 0) {
					dd.gl -= 0.05;
					rp = true;
				}
			}
		}
		if (rp)
			cl();
		if (d && !mp.isEmpty()) {
			double spd = 10.0, dd = spd;
			while (dd > 0 && cs < mp.size()) {
				Line2D.Double ln = mp.get(cs).l;
				double l2 = ln.getP1().distance(ln.getP2()), rm = l2 - sd;
				if (dd < rm) {
					sd += dd;
					dd = 0;
				} else {
					dd -= rm;
					cs++;
					sd = 0;
				}
			}
			if (cs < mp.size()) {
				Line2D.Double ln = mp.get(cs).l;
				double p = sd / ln.getP1().distance(ln.getP2());
				dx2 = ln.x1 + (ln.x2 - ln.x1) * p;
				dy2 = ln.y1 + (ln.y2 - ln.y1) * p;
			} else
				d = false;
			rp = true;
		}
		if (wn && wa < 1.0) {
			wa += 0.03;
			rp = true;
		}
		if (rp)
			repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		if (sk > 0)
			g2.translate((int) (Math.random() * 8 - 4), (int) (Math.random() * 8 - 4));
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fd));
		g2.setColor(new Color(15, 15, 25));
		g2.fillRect(-10, -10, getWidth() + 20, getHeight() + 20);
		for (Receiver r : rs)
			r.draw(g2);
		for (Obj o : os) {
			o.draw(g2);
			if (!wn && !ov && (o instanceof Mirror || o instanceof Splitter)) {
				if (o instanceof Mirror && (((Mirror) o).fx || ((Mirror) o).rt))
					continue;
				boolean hv = false;
				if (o instanceof Mirror) {
					Mirror m = (Mirror) o;
					hv = Math.hypot(mx - m.x, my - m.y) < 25 || Math.hypot(mx - m.x1, my - m.y1) < 30
							|| Math.hypot(mx - m.x2, my - m.y2) < 30;
				} else {
					Splitter s = (Splitter) o;
					hv = Math.hypot(mx - s.x, my - s.y) < 25 || Math.hypot(mx - s.x1, my - s.y1) < 30
							|| Math.hypot(mx - s.x2, my - s.y2) < 30;
				}
				if (hv) {
					g2.setColor(new Color(255, 255, 255, 200));
					g2.setStroke(new BasicStroke(2));
					if (o instanceof Mirror) {
						Mirror m = (Mirror) o;
						g2.draw(new Line2D.Double(m.x1, m.y1, m.x2, m.y2));
					} else {
						Splitter s = (Splitter) o;
						g2.draw(new Line2D.Double(s.x1, s.y1, s.x2, s.y2));
					}
				}
			}
		}
		g2.setColor(Color.YELLOW);
		g2.fillOval(sx - 10, sy - 10, 20, 20);
		g2.setColor(Color.WHITE);
		g2.setStroke(new BasicStroke(2));
		g2.drawOval(sx - 12, sy - 12, 24, 24);
		if (d && !mp.isEmpty()) {
			for (Segment s : pt) {
				if (s.mn) {
					g2.setColor(new Color(s.c.getRed(), s.c.getGreen(), s.c.getBlue(), 150));
					g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10,
							new float[] { 10, 10 }, 0));
				} else {
					g2.setColor(new Color(s.c.getRed(), s.c.getGreen(), s.c.getBlue(), 60));
					g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10,
							new float[] { 5, 5 }, 0));
				}
				g2.draw(s.l);
			}
			g2.setColor(Color.ORANGE);
			g2.fillOval((int) dx2 - 8, (int) dy2 - 8, 16, 16);
			g2.setColor(Color.WHITE);
			g2.drawOval((int) dx2 - 8, (int) dy2 - 8, 16, 16);
		} else if (sh) {
			for (Segment s : pt) {
				if (wn) {
					if (s.mn) {
						g2.setColor(new Color(42, 255, 42, 100));
						g2.setStroke(new BasicStroke(14, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
						g2.draw(s.l);
						g2.setColor(s.c);
						g2.setStroke(new BasicStroke(6));
						g2.draw(s.l);
					} else {
						g2.setColor(new Color(255, 0, 0, 60));
						g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10,
								new float[] { 5, 5 }, 0));
						g2.draw(s.l);
					}
				} else {
					if (s.mn) {
						g2.setColor(s.c);
						g2.setStroke(new BasicStroke(6));
						g2.draw(s.l);
						g2.setColor(Color.WHITE);
						g2.setStroke(new BasicStroke(2));
						g2.draw(s.l);
					} else {
						g2.setColor(new Color(s.c.getRed(), s.c.getGreen(), s.c.getBlue(), 60));
						g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10,
								new float[] { 5, 5 }, 0));
						g2.draw(s.l);
					}
				}
			}
		}
		g2.dispose();
		Graphics2D u = (Graphics2D) g.create();
		u.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		du(u);
		u.dispose();
	}

	void du(Graphics2D g) {
		g.setFont(new Font("Arial", Font.BOLD, 16));
		g.setColor(Color.WHITE);
		g.drawString("Ходов: " + tn, 20, 120);
		for (int i = 0; i < 3; i++) {
			if (i < lv) {
				g.setColor(Color.GREEN);
				g.fillRoundRect(20 + i * 30, 20, 20, 20, 5, 5);
			} else {
				g.setColor(Color.DARK_GRAY);
				g.drawRoundRect(20 + i * 30, 20, 20, 20, 5, 5);
			}
		}
		if (l > 0) {
			g.setColor(tm < 15 ? Color.RED : Color.CYAN);
			g.drawString("Время: " + tm + "с", 140, 37);
		}
		if (ov || wn) {
			int w = (int) (600 * Math.min(1.0, wa * 2)), h = (int) (180 * Math.min(1.0, wa * 2));
			int x = (getWidth() - w) / 2, y = (getHeight() - h) / 2;
			g.setColor(new Color(15, 15, 25, 220));
			g.fillRoundRect(x, y, w, h, 30, 30);
			g.setColor(ov ? Color.RED : Color.GREEN);
			g.setFont(new Font("Verdana", Font.BOLD, 36));
			String t = ov ? "ИГРА ОКОНЧЕНА" : "УРОВЕНЬ ПРОЙДЕН!";
			int tx = (getWidth() - g.getFontMetrics().stringWidth(t)) / 2;
			g.drawString(t, tx, y + 70);
			g.setColor(Color.WHITE);
			g.setFont(new Font("Arial", Font.BOLD, 18));
			if (wn) {
				t = "Потрачено ходов: " + tn;
				tx = (getWidth() - g.getFontMetrics().stringWidth(t)) / 2;
				g.drawString(t, tx, y + 110);
				t = "ПРОБЕЛ - Далее";
			} else
				t = "R - Заново | ПРОБЕЛ - В меню";
			tx = (getWidth() - g.getFontMetrics().stringWidth(t)) / 2;
			g.drawString(t, tx, y + 150);
		} else {
			g.setColor(Color.WHITE);
			if (!d && !sh) {
				g.drawString("D: Дротик", 20, 70);
				g.drawString("ПРОБЕЛ: Лазер", 20, 95);
				if (l > 0) {
					g.setColor(Color.GRAY);
					g.drawString("H: Решение", 20, 145);
				}
				if (l == 3) {
					g.setColor(Color.PINK);
					g.drawString("Призма: белый → RGB", 20, 170);
					g.setColor(Color.ORANGE);
					g.drawString("Хрупкое зеркало ломается при повороте", 20, 195);
					g.setColor(Color.CYAN);
					g.drawString("Вращающееся: ловите момент", 20, 220);
				}
				if (l == 4) {
					g.setColor(new Color(100, 255, 200));
					g.drawString("Алмаз: луч расщепляется на 2", 20, 170);
					g.setColor(new Color(150, 200, 255));
					g.drawString("Движущаяся стена: ждите, когда отъедет", 20, 195);
					g.setColor(new Color(255, 180, 50));
					g.drawString("Взрывная стена: 1 выстрел её уничтожает", 20, 220);
				}
			}
		}
	}

	double tr(double rx, double ry, double dx, double dy, Rectangle r) {
		double tmn = 0.01, tmx = Double.MAX_VALUE;
		if (Math.abs(dx) > 1e-8) {
			double t1 = (r.x - rx) / dx, t2 = (r.x + r.width - rx) / dx;
			tmn = Math.max(tmn, Math.min(t1, t2));
			tmx = Math.min(tmx, Math.max(t1, t2));
		} else if (rx < r.x - 0.5 || rx > r.x + r.width + 0.5)
			return -1;
		if (Math.abs(dy) > 1e-8) {
			double t1 = (r.y - ry) / dy, t2 = (r.y + r.height - ry) / dy;
			tmn = Math.max(tmn, Math.min(t1, t2));
			tmx = Math.min(tmx, Math.max(t1, t2));
		} else if (ry < r.y - 0.5 || ry > r.y + r.height + 0.5)
			return -1;
		if (tmn > tmx || tmx < 0.01)
			return -1;
		return tmn;
	}
}