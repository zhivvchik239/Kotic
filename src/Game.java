import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import java.util.*;

public class Game extends JPanel implements ActionListener {
	public static Rectangle bb(Obj o) {
		if (o instanceof Mirror) {
			Mirror m = (Mirror) o;
			int a1 = (int) Math.min(m.x1, m.x2) - 5, b1 = (int) Math.max(m.x1, m.x2) + 5;
			int c1 = (int) Math.min(m.y1, m.y2) - 5, d1 = (int) Math.max(m.y1, m.y2) + 5;
			return new Rectangle(a1, c1, b1 - a1, d1 - c1);
		} else if (o instanceof OneWayMirror) {
			OneWayMirror m = (OneWayMirror) o;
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
		} else if (o instanceof Lens) {
			Lens l = (Lens) o;
			return new Rectangle((int) l.x - l.r, (int) l.y - l.r / 2, l.r * 2, l.r);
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

	public ArrayList<Obj> os = new ArrayList<>();
	public ArrayList<Mirror> ms = new ArrayList<>();
	public ArrayList<Receiver> rs = new ArrayList<>();
	public ArrayList<Segment> pt = new ArrayList<>();
	public ArrayList<Segment> mp = new ArrayList<>();
	public ArrayList<Wall> ew = new ArrayList<>();
	public ArrayList<Particle> parts = new ArrayList<>();

	public boolean hr = false, hs = false;
	public int sx = 100, sy = 500;
	public boolean d = false, sh = false, wn = false, ov = false;
	public int l, lv = 3, tm = 90;
	public int tn = 0;
	public double at = 0;
	public javax.swing.Timer st, an;

	Obj ao = null;
	double da, dx2, dy2;
	int cs = 0;
	double sd = 0, wa = 0;
	float fd = 0f, flash = 0f;
	int sk = 0;
	int mx = -1, my = -1;

	int[][] stars = new int[60][3];
	double pulseTime = 0;
	float dashPhase = 0;

	public Game(int ll) {
		l = ll;
		GameProgress.load();
		setBackground(new Color(10, 12, 20));
		setFocusable(true);

		Random rand = new Random();
		for (int i = 0; i < stars.length; i++) {
			stars[i][0] = rand.nextInt(800);
			stars[i][1] = rand.nextInt(600);
			stars[i][2] = 1 + rand.nextInt(3);
		}

		try {
			BufferedImage cursorImg = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
			Graphics2D cg = cursorImg.createGraphics();
			cg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			cg.setColor(new Color(42, 255, 255, 200));
			cg.setStroke(new BasicStroke(2));
			cg.drawLine(16, 4, 16, 28);
			cg.drawLine(4, 16, 28, 16);
			cg.drawOval(10, 10, 12, 12);
			cg.dispose();
			setCursor(Toolkit.getDefaultToolkit().createCustomCursor(cursorImg, new Point(16, 16), "cross"));
		} catch (Exception ignored) {
		}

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
						cl();
						repaint();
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
						cl();
						repaint();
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
					if (hr) {
						for (Receiver r : rs)
							if (r.hit)
								addParts(r.x + r.w / 2, r.y + r.h / 2, r.c, 50);
						for (Segment s : pt)
							if (s.mn)
								addParts(s.l.x2, s.l.y2, s.c, 20);
						wn = true;
						flash = 1.0f;
						st.stop();
						if (GameProgress.lv < l + 2) {
							GameProgress.lv = l + 2;
							GameProgress.save();
						}
						Sound.play("boom");
					} else {
						lv--; // Жизнь отнимается ТОЛЬКО при промахе
						if (!ew.isEmpty()) {
							for (Wall w : ew) {
								addParts(w.x + w.w / 2, w.y + w.h / 2, Color.ORANGE, 30);
								os.remove(w);
							}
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
		parts.clear();
		tn = 0;
		fd = 0f;
		at = 0;
		flash = 0f;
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

	void addParts(double x, double y, Color c, int count) {
		if (parts.size() > 400)
			return;
		for (int i = 0; i < count; i++)
			parts.add(new Particle(x, y, c));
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

	public void cl() {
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
				if (!hR.hit)
					hR.hitAnim = 1.0;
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
			} else if (ht instanceof Lens) {
				Lens ln = (Lens) ht;
				pt.add(new Segment(new Line2D.Double(r.x, r.y, hx, hy), r.c, r.mn));
				double nx = (hx - ln.x) / ln.r, ny = (hy - ln.y) / ln.r;
				double ndx = r.dx - nx * 0.5, ndy = r.dy - ny * 0.5;
				double len = Math.hypot(ndx, ndy);
				if (len == 0)
					len = 1;
				q.add(new Ray(hx + (ndx / len) * 2, hy + (ndy / len) * 2, ndx / len, ndy / len, r.c, r.wr, r.wn, r.mn));
			} else if (ht instanceof Diamond) {
				Diamond dd = (Diamond) ht;
				dd.gl = 1.0;
				pt.add(new Segment(new Line2D.Double(r.x, r.y, dd.x, dd.y), r.c, r.mn));
				double px1 = -r.dy, py1 = r.dx, px2 = r.dy, py2 = -r.dx;
				double of = dd.r + 5;
				double ox1 = dd.x + px1 * of, oy1 = dd.y + py1 * of;
				double ox2 = dd.x + px2 * of, oy2 = dd.y + py2 * of;
				pt.add(new Segment(new Line2D.Double(dd.x, dd.y, ox1, oy1), r.c, r.mn));
				pt.add(new Segment(new Line2D.Double(dd.x, dd.y, ox2, oy2), r.c, r.mn));
				q.add(new Ray(ox1, oy1, px1, py1, r.c, r.wr, r.wn, r.mn));
				q.add(new Ray(ox2, oy2, px2, py2, r.c, r.wr, r.wn, r.mn));
			} else if (ht instanceof OneWayMirror) {
				OneWayMirror ow = (OneWayMirror) ht;
				pt.add(new Segment(new Line2D.Double(r.x, r.y, hx, hy), r.c, r.mn));
				double nx = -Math.sin(ow.a), ny = Math.cos(ow.a);
				if (r.dx * nx + r.dy * ny < 0) {
					double dt = r.dx * (ow.x2 - ow.x1) + r.dy * (ow.y2 - ow.y1);
					double mg = Math.hypot(ow.x2 - ow.x1, ow.y2 - ow.y1);
					double ddx = ow.x2 - ow.x1, ddy = ow.y2 - ow.y1;
					double l2 = ddx * ddx + ddy * ddy;
					double px = (dt / l2) * ddx, py = (dt / l2) * ddy;
					double ndx = 2 * px - r.dx, ndy = 2 * py - r.dy;
					q.add(new Ray(hx + ndx * 2.0, hy + ndy * 2.0, ndx, ndy, r.c, r.wr, r.wn, r.mn));
				} else {
					q.add(new Ray(hx + r.dx * 2, hy + r.dy * 2, r.dx, r.dy, r.c, r.wr, r.wn, r.mn));
				}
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
		flash = 0;
		parts.clear();
		cl();
		repaint();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		at += 0.016;

		pulseTime += 0.05;
		dashPhase += 2f;
		if (dashPhase >= 30f)
			dashPhase = 0;

		Random rand = new Random();
		for (int i = 0; i < stars.length; i++) {
			stars[i][0] -= stars[i][2];
			if (stars[i][0] < 0) {
				stars[i][0] = 800;
				stars[i][1] = rand.nextInt(600);
			}
		}

		for (Receiver r : rs) {
			if (r.hitAnim > 0) {
				r.hitAnim -= 0.04;
			}
		}

		if (fd < 1.0f) {
			fd = Math.min(1.0f, fd + 0.05f);
		}

		for (int i = parts.size() - 1; i >= 0; i--) {
			Particle p = parts.get(i);
			p.update();
			if (p.life <= 0)
				parts.remove(i);
		}

		if (flash > 0) {
			flash -= 0.05f;
			if (flash < 0)
				flash = 0;
		}

		if (wn || ov) {
			if (wn && wa < 1.0) {
				wa += 0.03;
			}
			repaint();
			return;
		}

		if (sk > 0) {
			sk--;
		}

		boolean logicChanged = false;

		for (Obj o : os) {
			if (o instanceof Wall && ((Wall) o).mv) {
				((Wall) o).up(at);
				logicChanged = true;
			}
		}
		if (!sh && !d) {
			for (Obj o : os) {
				if (o instanceof Mirror && ((Mirror) o).rt) {
					((Mirror) o).a += ((Mirror) o).rs;
					((Mirror) o).up();
					logicChanged = true;
				}
			}
		}
		for (Obj o : os) {
			if (o instanceof Mixer) {
				Mixer m = (Mixer) o;
				if (m.gl > 0) {
					m.gl -= 0.05;
				}
			} else if (o instanceof Splitter) {
				Splitter s = (Splitter) o;
				if (s.gl > 0) {
					s.gl -= 0.05;
				}
			} else if (o instanceof Diamond) {
				Diamond dd = (Diamond) o;
				if (dd.gl > 0) {
					dd.gl -= 0.05;
				}
			}
		}

		if (logicChanged)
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
		}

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

		g2.setColor(new Color(10, 12, 20));
		g2.fillRect(-10, -10, getWidth() + 20, getHeight() + 20);

		for (int i = 0; i < stars.length; i++) {
			int alpha = 30 + stars[i][2] * 20;
			g2.setColor(new Color(255, 255, 255, alpha));
			g2.fillOval(stars[i][0], stars[i][1], stars[i][2], stars[i][2]);
		}

		for (Receiver r : rs)
			r.draw(g2);

		for (Obj o : os)
			o.draw(g2);

		// КРАСИВЫЙ ИСТОЧНИК СВЕТА
		g2.setColor(new Color(30, 30, 45));
		g2.fillOval(sx - 22, sy - 22, 44, 44);
		g2.setColor(new Color(255, 255, 0, 100));
		g2.fillOval(sx - 16, sy - 16, 32, 32);
		g2.setColor(Color.YELLOW);
		g2.fillOval(sx - 10, sy - 10, 20, 20);
		g2.setColor(Color.WHITE);
		g2.fillOval(sx - 5, sy - 5, 10, 10);

		// ПУЛЬСАЦИЯ ИСТОЧНИКА
		double pSize = (Math.sin(pulseTime) + 1) / 2;
		int ringR = 15 + (int) (pSize * 30);
		g2.setColor(new Color(255, 255, 0, (int) (100 * (1 - pSize))));
		g2.setStroke(new BasicStroke(2));
		g2.drawOval(sx - ringR, sy - ringR, ringR * 2, ringR * 2);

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
						g2.setColor(new Color(42, 255, 42, 50));
						g2.setStroke(new BasicStroke(20, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
						g2.draw(s.l);
						g2.setColor(new Color(42, 255, 42, 150));
						g2.setStroke(new BasicStroke(10));
						g2.draw(s.l);
						g2.setColor(Color.WHITE);
						g2.setStroke(new BasicStroke(4));
						g2.draw(s.l);
					} else {
						g2.setColor(new Color(255, 0, 0, 60));
						g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10,
								new float[] { 5, 5 }, 0));
						g2.draw(s.l);
					}
				} else {
					if (s.mn) {
						// ОБЪЕМНЫЙ ЛАЗЕР
						g2.setColor(new Color(s.c.getRed(), s.c.getGreen(), s.c.getBlue(), 40));
						g2.setStroke(new BasicStroke(24, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
						g2.draw(s.l);

						g2.setColor(new Color(s.c.getRed(), s.c.getGreen(), s.c.getBlue(), 150));
						g2.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
						g2.draw(s.l);

						g2.setColor(Color.WHITE);
						g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
						g2.draw(s.l);

						g2.setColor(Color.WHITE);
						g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10,
								new float[] { 10, 15 }, dashPhase));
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

		for (Particle p : parts) {
			int alpha = (int) (p.life / p.maxLife * 255);
			if (alpha < 0)
				alpha = 0;
			g2.setColor(new Color(p.c.getRed(), p.c.getGreen(), p.c.getBlue(), alpha / 3));
			g2.fillOval((int) p.x - 8, (int) p.y - 8, 16, 16);
			g2.setColor(new Color(p.c.getRed(), p.c.getGreen(), p.c.getBlue(), alpha));
			g2.fillOval((int) p.x - 3, (int) p.y - 3, 6, 6);
		}

		g2.dispose();

		if (flash > 0) {
			Graphics2D fg = (Graphics2D) g.create();
			fg.setColor(new Color(255, 255, 255, (int) (flash * 255)));
			fg.fillRect(0, 0, getWidth(), getHeight());
			fg.dispose();
		}

		Graphics2D u = (Graphics2D) g.create();
		u.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		du(u);
		u.dispose();
	}

	void du(Graphics2D g) {
		int panelW = 260, panelH = 50;
		g.setColor(new Color(15, 15, 25, 200));
		g.fillRoundRect(15, 15, panelW, panelH, 20, 20);
		g.setColor(new Color(255, 255, 255, 30));
		g.setStroke(new BasicStroke(2));
		g.drawRoundRect(15, 15, panelW, panelH, 20, 20);

		for (int i = 0; i < 3; i++) {
			int cx = 35 + i * 30;
			int cy = 35;
			int s = 7;

			if (i < lv) {
				g.setColor(new Color(255, 50, 50, 80));
				g.fillOval(cx - s * 2, cy - s, s * 4, s * 4);
				g.setColor(new Color(255, 60, 60));
			} else {
				g.setColor(Color.DARK_GRAY);
			}

			g.fillOval(cx - s * 2, cy - s, s * 2, s * 2);
			g.fillOval(cx, cy - s, s * 2, s * 2);
			int[] px = { cx - s * 2, cx + s * 2, cx };
			int[] py = { cy, cy, cy + s * 2 };
			g.fillPolygon(px, py, 3);

			if (i >= lv) {
				g.setColor(Color.BLACK);
				g.setStroke(new BasicStroke(2));
				int[] crackX = { cx, cx - 3, cx + 2, cx };
				int[] crackY = { cy - s, cy, cy + s, cy + s * 2 };
				g.drawPolyline(crackX, crackY, 4);
			}
		}

		g.setColor(Color.WHITE);
		g.setFont(new Font("Arial", Font.BOLD, 16));
		g.drawString("Ходов: " + tn, 140, 46);

		if (l > 0) {
			int timerX = panelW + 30;
			g.setColor(new Color(15, 15, 25, 200));
			g.fillRoundRect(timerX, 15, 120, 50, 20, 20);
			g.setColor(new Color(255, 255, 255, 30));
			g.setStroke(new BasicStroke(2));
			g.drawRoundRect(timerX, 15, 120, 50, 20, 20);

			int clkCx = timerX + 30;
			int clkCy = 40;
			int rad = 14;

			g.setColor(new Color(10, 10, 15));
			g.fillOval(clkCx - rad, clkCy - rad, rad * 2, rad * 2);

			g.setColor(tm < 15 ? Color.RED : Color.CYAN);
			g.setStroke(new BasicStroke(2));
			g.drawOval(clkCx - rad, clkCy - rad, rad * 2, rad * 2);

			for (int k = 0; k < 12; k++) {
				double ang = Math.toRadians(k * 30 - 90);
				int x1 = clkCx + (int) (Math.cos(ang) * (rad - 3));
				int y1 = clkCy + (int) (Math.sin(ang) * (rad - 3));
				int x2 = clkCx + (int) (Math.cos(ang) * rad);
				int y2 = clkCy + (int) (Math.sin(ang) * rad);
				g.drawLine(x1, y1, x2, y2);
			}

			double secAngle = Math.toRadians((tm % 60) * 6 - 90);
			int hx = clkCx + (int) (Math.cos(secAngle) * (rad - 4));
			int hy = clkCy + (int) (Math.sin(secAngle) * (rad - 4));
			g.setColor(tm < 15 ? Color.RED : Color.WHITE);
			g.setStroke(new BasicStroke(2));
			g.drawLine(clkCx, clkCy, hx, hy);
			g.fillOval(clkCx - 2, clkCy - 2, 4, 4);

			g.setColor(tm < 15 ? Color.RED : Color.CYAN);
			g.setFont(new Font("Arial", Font.BOLD, 16));
			g.drawString(tm + "с", timerX + 55, 46);
		}

		if (l == 3 && !ov && !wn) {
			int cx = getWidth() - 160, cy = 15;
			g.setColor(new Color(15, 15, 25, 200));
			g.fillRoundRect(cx, cy, 145, 50, 20, 20);
			g.setColor(Color.WHITE);
			g.setFont(new Font("Arial", Font.BOLD, 12));
			g.drawString("ЦЕЛИ:", cx + 10, cy + 20);

			Color[] cols = { Color.RED, Color.GREEN, Color.BLUE };
			String[] names = { "R", "G", "B" };
			for (int i = 0; i < 3; i++) {
				boolean hit = false;
				for (Receiver r : rs)
					if (r.c.getRGB() == cols[i].getRGB() && r.hit)
						hit = true;

				g.setColor(hit ? cols[i] : new Color(cols[i].getRed(), cols[i].getGreen(), cols[i].getBlue(), 50));
				g.fillRoundRect(cx + 50 + i * 30, cy + 10, 25, 25, 8, 8);
				g.setColor(Color.WHITE);
				g.drawString(names[i], cx + 59 + i * 30, cy + 27);
			}
		}

		if (ov || wn) {
			int w = (int) (600 * Math.min(1.0, wa * 2)), h = (int) (180 * Math.min(1.0, wa * 2));
			int x = (getWidth() - w) / 2, y = (getHeight() - h) / 2;
			g.setColor(new Color(15, 15, 25, 220));
			g.fillRoundRect(x, y, w, h, 30, 30);
			g.setColor(ov ? Color.RED : Color.GREEN);
			g.setFont(new Font("Verdana", Font.BOLD, 36));
			String t = ov ? "ИГРА ОКОНЧЕНА" : "УРОВЕНЬ ПРОЙДЕН!";
			int tx = x + (w - g.getFontMetrics().stringWidth(t)) / 2;
			g.drawString(t, tx, y + 70);

			g.setColor(Color.WHITE);
			g.setFont(new Font("Arial", Font.BOLD, 18));
			if (wn) {
				t = "Потрачено ходов: " + tn;
				tx = x + (w - g.getFontMetrics().stringWidth(t)) / 2;
				g.drawString(t, tx, y + 110);
				t = "ПРОБЕЛ - Далее";
			} else
				t = "R - Заново | ПРОБЕЛ - В меню";
			tx = x + (w - g.getFontMetrics().stringWidth(t)) / 2;
			g.drawString(t, tx, y + 150);
		} else {
			g.setColor(new Color(255, 255, 255, 80));
			g.setFont(new Font("Arial", Font.PLAIN, 12));
			g.drawString("ПРОБЕЛ - Выстрел  |  H - Сброс  |  D - Дротик", getWidth() / 2 - 150, getHeight() - 15);
		}
	}

	public static double tr(double rx, double ry, double dx, double dy, Rectangle r) {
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

	public static double gc(double rx, double ry, double dx, double dy, double cx, double cy, double r) {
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
}