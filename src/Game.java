import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

public class Game extends JPanel implements ActionListener {

	abstract class Obj {
		public double x, y;

		public abstract double getT(double rx, double ry, double dx, double dy);

		public abstract void draw(Graphics2D g);
	}

	class Mir extends Obj {
		double len, ang, solA;
		double x1, y1, x2, y2;
		boolean isF;

		Mir(double cx, double cy, double l, double a, boolean f) {
			x = cx;
			y = cy;
			len = l;
			ang = a;
			solA = a;
			isF = f;
			updateCoords();
		}

		void updateCoords() {
			x1 = x - (len / 2) * Math.cos(ang);
			y1 = y - (len / 2) * Math.sin(ang);
			x2 = x + (len / 2) * Math.cos(ang);
			y2 = y + (len / 2) * Math.sin(ang);
		}

		@Override
		public double getT(double rx, double ry, double dx, double dy) {
			double mx = x2 - x1, my = y2 - y1;
			double d = dx * my - dy * mx;

			if (Math.abs(d) < 0.01) {
				double dist = Math.abs((rx - x1) * my - (ry - y1) * mx) / Math.sqrt(mx * mx + my * my);
				if (dist < 15) {
					double t1 = (x1 - rx) * dx + (y1 - ry) * dy;
					double t2 = (x2 - rx) * dx + (y2 - ry) * dy;
					double mt = Math.min(t1, t2);
					double xt = Math.max(t1, t2);
					if (xt > 0)
						return (mt > 0) ? mt : 0.1;
				}
				return -1;
			}

			double t = ((x1 - rx) * my - (y1 - ry) * mx) / d;
			double u = ((x1 - rx) * dy - (y1 - ry) * dx) / d;

			if (t > 0.01 && u >= -0.05 && u <= 1.05)
				return t;
			return -1;
		}

		@Override
		public void draw(Graphics2D g) {
			g.setColor(isF ? new Color(255, 100, 100) : Color.CYAN);
			g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.draw(new Line2D.Double(x1, y1, x2, y2));

			g.setColor(Color.WHITE);
			int r = isF ? 6 : 8;
			g.fillOval((int) x1 - r, (int) y1 - r, r * 2, r * 2);
			g.fillOval((int) x2 - r, (int) y2 - r, r * 2, r * 2);
		}
	}

	class W extends Obj {
		int w, h;

		W(int x, int y, int w, int h) {
			this.x = x;
			this.y = y;
			this.w = w;
			this.h = h;
		}

		@Override
		public double getT(double rx, double ry, double dx, double dy) {
			return tRect(rx, ry, dx, dy, new Rectangle((int) x, (int) y, w, h));
		}

		@Override
		public void draw(Graphics2D g) {
			g.setColor(new Color(70, 70, 90));
			g.fillRoundRect((int) x, (int) y, w, h, 10, 10);
			g.setColor(new Color(255, 80, 80, 200));
			g.setStroke(new BasicStroke(3));
			g.drawRoundRect((int) x, (int) y, w, h, 10, 10);
			g.setColor(new Color(255, 80, 80, 80));
			g.drawLine((int) x + 5, (int) y + 5, (int) x + w - 5, (int) y + h - 5);
			g.drawLine((int) x + w - 5, (int) y + 5, (int) x + 5, (int) y + h - 5);
		}
	}

	class Spl extends Obj {
		double x1, y1, x2, y2, len, ang;

		Spl(double cx, double cy, double l, double a) {
			x = cx;
			y = cy;
			len = l;
			ang = a;
			updateCoords();
		}

		void updateCoords() {
			x1 = x - (len / 2) * Math.cos(ang);
			y1 = y - (len / 2) * Math.sin(ang);
			x2 = x + (len / 2) * Math.cos(ang);
			y2 = y + (len / 2) * Math.sin(ang);
		}

		@Override
		public double getT(double rx, double ry, double dx, double dy) {
			double mx = x2 - x1, my = y2 - y1;
			double d = dx * my - dy * mx;
			if (Math.abs(d) < 0.001)
				return -1;
			double t = ((x1 - rx) * my - (y1 - ry) * mx) / d;
			double u = ((x1 - rx) * dy - (y1 - ry) * dx) / d;
			if (t > 0.01 && u >= -0.1 && u <= 1.1)
				return t;
			return -1;
		}

		@Override
		public void draw(Graphics2D g) {
			g.setColor(Color.MAGENTA);
			g.setStroke(new BasicStroke(6));
			g.draw(new Line2D.Double(x1, y1, x2, y2));
			g.setColor(Color.WHITE);
			g.fillOval((int) x1 - 5, (int) y1 - 5, 10, 10);
			g.fillOval((int) x2 - 5, (int) y2 - 5, 10, 10);
			g.drawOval((int) x - 15, (int) y - 15, 30, 30);
		}
	}

	class R {
		double x, y, dx, dy;

		R(double x, double y, double dx, double dy) {
			this.x = x;
			this.y = y;
			double l = Math.hypot(dx, dy);
			if (l == 0)
				l = 1;
			this.dx = dx / l;
			this.dy = dy / l;
		}
	}

	class Part {
		double x, y, vx, vy, life, maxLife;
		Color c;

		Part(double x, double y, Color c) {
			this.x = x;
			this.y = y;
			this.c = c;
			maxLife = 30 + Math.random() * 20;
			life = maxLife;
			double a = Math.random() * Math.PI * 2;
			double s = 2 + Math.random() * 4;
			vx = Math.cos(a) * s;
			vy = Math.sin(a) * s;
		}
	}

	ArrayList<Obj> objs = new ArrayList<>();
	ArrayList<Mir> mirs = new ArrayList<>();
	ArrayList<Part> parts = new ArrayList<>();
	ArrayList<Line2D.Double> path = new ArrayList<>();

	boolean hitRec = false, hitSrc = false;
	int sx = 100, sy = 500, recX = 650, recY = 150, recW = 60, recH = 60;
	boolean dFly = false, shoot = false, win = false, over = false;
	int lvl, lives = 3, time = 90;
	Timer tm, anim;
	int actM = -1;
	double drag;
	double dx, dy;
	int seg = 0;
	double dDist = 0, animP = 0;

	public Game(int l) {
		lvl = l;
		setBackground(new Color(15, 15, 25));
		setFocusable(true);
		load();

		addMouseListener(new MouseAdapter() {
			public void mousePressed(MouseEvent e) {
				if (win || shoot || over)
					return;
				int mx = e.getX(), my = e.getY();
				for (int i = 0; i < mirs.size(); i++) {
					Mir m = mirs.get(i);
					if (m.isF)
						continue;

					double dc = Math.hypot(mx - m.x, my - m.y);
					double d1 = Math.hypot(mx - m.x1, my - m.y1);
					double d2 = Math.hypot(mx - m.x2, my - m.y2);

					if (dc < 25) {
						m.ang += Math.PI / 2;
						m.updateCoords();
						reset();
						return;
					}
					if (Math.min(d1, d2) < 30) {
						actM = i;
						drag = Math.atan2(my - m.y, mx - m.x);
						return;
					}
				}
			}

			public void mouseReleased(MouseEvent e) {
				actM = -1;
			}
		});

		addMouseMotionListener(new MouseAdapter() {
			public void mouseDragged(MouseEvent e) {
				if (win || shoot || over || actM == -1)
					return;
				Mir m = mirs.get(actM);
				if (m.isF)
					return;
				double a = Math.atan2(e.getY() - m.y, e.getX() - m.x);
				m.ang += (a - drag);
				drag = a;
				m.updateCoords();
				reset();
			}
		});

		addKeyListener(new KeyAdapter() {
			public void keyPressed(KeyEvent e) {
				if (over || win) {
					if (e.getKeyCode() == KeyEvent.VK_SPACE) {
						JFrame f = (JFrame) SwingUtilities.getWindowAncestor(Game.this);
						if (f != null)
							f.dispose();
						new LevelSelect();
					}
					if (e.getKeyCode() == KeyEvent.VK_R && over) {
						lives = 3;
						time = 90;
						over = false;
						load();
						tm.start();
						reset();
					}
					return;
				}

				if (e.getKeyCode() == KeyEvent.VK_H && !win && !shoot && !dFly) {
					for (Mir m : mirs) {
						if (!m.isF) {
							m.ang = m.solA;
							m.updateCoords();
						}
					}
					reset();
				}

				if (e.getKeyCode() == KeyEvent.VK_D && !win && !shoot && !dFly) {
					dFly = true;
					seg = 0;
					dDist = 0;
					repaint();
				}

				if (e.getKeyCode() == KeyEvent.VK_SPACE && !win && !shoot && !dFly) {
					shoot = true;
					lives--;
					if (hitRec) {
						win = true;
						tm.stop();
						boom(recX + recW / 2.0, recY + recH / 2.0, Color.GREEN);
						if (GameProgress.maxLvl < lvl + 2)
							GameProgress.maxLvl = lvl + 2;
					} else {
						if (hitSrc)
							boom(sx, sy, Color.ORANGE);
						if (lives <= 0) {
							over = true;
							tm.stop();
						} else {
							Timer t = new Timer(1000, ev -> {
								shoot = false;
								reset();
							});
							t.setRepeats(false);
							t.start();
						}
					}
					repaint();
				}
			}
		});

		anim = new Timer(16, this);
		anim.start();

		if (lvl > 0) {
			tm = new Timer(1000, ev -> {
				if (!win && !over && !shoot) {
					time--;
					if (time <= 0) {
						time = 0;
						over = true;
						tm.stop();
					}
					repaint();
				}
			});
			tm.start();
		} else {
			tm = new Timer(1000, ev -> {
			});
		}
		reset();
	}

	private void load() {
		objs.clear();
		mirs.clear();
		if (lvl == 0) {
			sx = 100;
			sy = 500;
			recX = 650;
			recY = 150;
			addMirror(250, 500, 100, 0, false);
			addMirror(250, 200, 100, Math.PI / 2, false);
			addMirror(500, 200, 100, 0, false);
			addMirror(500, 350, 100, Math.PI / 2, false);
		} else {
			Gen.gen(lvl, this);
		}
	}

	public void addMirror(double x, double y, double l, double a, boolean f) {
		Mir m = new Mir(x, y, l, a, f);
		mirs.add(m);
		objs.add(m);
	}

	public void addWall(int x, int y, int w, int h) {
		objs.add(new W(x, y, w, h));
	}

	public void calc() {
		path.clear();
		hitRec = false;
		hitSrc = false;
		Queue<R> q = new LinkedList<>();
		q.add(new R(sx, sy, 1, 0));
		int c = 0;

		while (!q.isEmpty() && c < 50) {
			R r = q.poll();
			c++;
			double minT = Double.MAX_VALUE;
			Obj hit = null;
			boolean hR = false, hS = false;

			double tRec = tRect(r.x, r.y, r.dx, r.dy, new Rectangle(recX, recY, recW, recH));
			if (tRec > 0 && tRec < minT) {
				minT = tRec;
				hR = true;
			}

			boolean first = (Math.abs(r.x - sx) < 1 && Math.abs(r.y - sy) < 1);
			double tSrc = tRect(r.x, r.y, r.dx, r.dy, new Rectangle(sx - 15, sy - 15, 30, 30));

			if (!first && tSrc > 0 && tSrc < minT) {
				minT = tSrc;
				hS = true;
				hR = false;
				hit = null;
			}

			for (Obj o : objs) {
				double t = o.getT(r.x, r.y, r.dx, r.dy);
				if (t > 0 && t < minT) {
					minT = t;
					hit = o;
					hR = false;
					hS = false;
				}
			}

			if (minT == Double.MAX_VALUE) {
				path.add(new Line2D.Double(r.x, r.y, r.x + r.dx * 2000, r.y + r.dy * 2000));
				break;
			}

			double hx = r.x + r.dx * minT;
			double hy = r.y + r.dy * minT;

			if (hR) {
				path.add(new Line2D.Double(r.x, r.y, recX + recW / 2.0, recY + recH / 2.0));
				hitRec = true;
				break;
			}

			if (hS) {
				path.add(new Line2D.Double(r.x, r.y, sx, sy));
				hitSrc = true;
				break;
			}

			path.add(new Line2D.Double(r.x, r.y, hx, hy));

			if (hit instanceof Mir) {
				Mir m = (Mir) hit;
				double mx = m.x2 - m.x1, my = m.y2 - m.y1;
				double l2 = mx * mx + my * my;
				double dot = r.dx * mx + r.dy * my;
				double px = (dot / l2) * mx, py = (dot / l2) * my;
				double ndx = 2 * px - r.dx, ndy = 2 * py - r.dy;
				if (Math.abs(ndx - r.dx) < 0.05 && Math.abs(ndy - r.dy) < 0.05)
					break;
				q.add(new R(hx + ndx * 2.0, hy + ndy * 2.0, ndx, ndy));
			} else if (hit instanceof Spl) {
				Spl s = (Spl) hit;
				double mx = s.x2 - s.x1, my = s.y2 - s.y1;
				double l2 = mx * mx + my * my;
				double dot = r.dx * mx + r.dy * my;
				double px = (dot / l2) * mx, py = (dot / l2) * my;
				double ndx = 2 * px - r.dx, ndy = 2 * py - r.dy;
				q.add(new R(hx + ndx * 2.0, hy + ndy * 2.0, ndx, ndy));
				q.add(new R(hx + r.dx * 2.0, hy + r.dy * 2.0, r.dx, r.dy));
			}
		}
	}

	private void reset() {
		dFly = false;
		shoot = false;
		win = false;
		parts.clear();
		animP = 0;
		calc();
		repaint();
	}

	private void boom(double x, double y, Color c) {
		for (int i = 0; i < 40; i++) {
			parts.add(new Part(x, y, Math.random() > 0.5 ? c : Color.WHITE));
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		boolean rep = false;

		if (dFly && !path.isEmpty()) {
			double s = 8.0;
			double d = s;
			while (d > 0 && seg < path.size()) {
				Line2D.Double l = path.get(seg);
				double l2 = l.getP1().distance(l.getP2());
				double rem = l2 - dDist;
				if (d < rem) {
					dDist += d;
					d = 0;
				} else {
					d -= rem;
					seg++;
					dDist = 0;
				}
			}
			if (seg < path.size()) {
				Line2D.Double l = path.get(seg);
				double p = dDist / l.getP1().distance(l.getP2());
				dx = l.x1 + (l.x2 - l.x1) * p;
				dy = l.y1 + (l.y2 - l.y1) * p;
				if (dx < 0 || dx > getWidth() || dy < 0 || dy > getHeight())
					dFly = false;
			} else {
				dFly = false;
				if (hitSrc)
					boom(sx, sy, Color.ORANGE);
				else if (hitRec)
					boom(recX + recW / 2.0, recY + recH / 2.0, Color.GREEN);
			}
			rep = true;
		}

		if (!parts.isEmpty()) {
			for (int i = parts.size() - 1; i >= 0; i--) {
				Part p = parts.get(i);
				p.x += p.vx;
				p.y += p.vy;
				p.vx *= 0.92;
				p.vy *= 0.92;
				p.life--;
				if (p.life <= 0)
					parts.remove(i);
			}
			rep = true;
		}

		if (win && animP < 1.0) {
			animP += 0.03;
			rep = true;
		}
		if (rep)
			repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		g2.setColor(new Color(15, 15, 25));
		g2.fillRect(0, 0, getWidth(), getHeight());

		drawRec(g2);

		for (Obj o : objs)
			o.draw(g2);

		g2.setColor(Color.YELLOW);
		g2.fillOval(sx - 10, sy - 10, 20, 20);
		g2.setColor(Color.WHITE);
		g2.setStroke(new BasicStroke(2));
		g2.drawOval(sx - 12, sy - 12, 24, 24);

		if (dFly && !path.isEmpty()) {
			g2.setColor(new Color(255, 255, 255, 80));
			g2.setStroke(
					new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10, new float[] { 10, 10 }, 0));
			for (Line2D.Double l : path)
				g2.draw(l);

			g2.setColor(Color.ORANGE);
			g2.fillOval((int) dx - 8, (int) dy - 8, 16, 16);
			g2.setColor(Color.WHITE);
			g2.drawOval((int) dx - 8, (int) dy - 8, 16, 16);
		} else if (shoot) {
			for (Line2D.Double l : path) {
				if (win) {
					g2.setColor(new Color(42, 255, 42, 150));
					g2.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
					g2.draw(l);
					g2.setColor(Color.WHITE);
					g2.setStroke(new BasicStroke(3));
					g2.draw(l);
				} else {
					g2.setColor(new Color(255, 42, 42, 200));
					g2.setStroke(new BasicStroke(4));
					g2.draw(l);
				}
			}
		}

		for (Part p : parts) {
			float a = (float) (p.life / p.maxLife);
			g2.setColor(new Color(p.c.getRed(), p.c.getGreen(), p.c.getBlue(), (int) (a * 255)));
			g2.fillOval((int) p.x - 5, (int) p.y - 5, 10, 10);
		}

		drawUI(g2);
	}

	private void drawUI(Graphics2D g) {
		g.setFont(new Font("Arial", Font.BOLD, 16));
		for (int i = 0; i < 3; i++) {
			if (i < lives) {
				g.setColor(Color.GREEN);
				g.fillRoundRect(20 + i * 30, 20, 20, 20, 5, 5);
			} else {
				g.setColor(Color.DARK_GRAY);
				g.drawRoundRect(20 + i * 30, 20, 20, 20, 5, 5);
			}
		}
		if (lvl > 0) {
			g.setColor(time < 15 ? Color.RED : Color.CYAN);
			g.drawString("Время: " + time + "с", 140, 37);
		}

		if (over || win) {
			g.setColor(new Color(0, 0, 0, 200));
			g.fillRoundRect(150, 230, 500, 150, 30, 30);
			g.setColor(over ? Color.RED : Color.GREEN);
			g.setFont(new Font("Verdana", Font.BOLD, 40));
			String txt = over ? "ИГРА ОКОНЧЕНА" : "УРОВЕНЬ ПРОЙДЕН!";
			int x = (getWidth() - g.getFontMetrics().stringWidth(txt)) / 2;
			g.drawString(txt, x, 280);

			g.setColor(Color.WHITE);
			g.setFont(new Font("Arial", Font.BOLD, 18));
			txt = over ? "R - Заново | ПРОБЕЛ - В меню" : "ПРОБЕЛ - Далее";
			x = (getWidth() - g.getFontMetrics().stringWidth(txt)) / 2;
			g.drawString(txt, x, 330);
		} else {
			g.setColor(Color.WHITE);
			if (!dFly && !shoot) {
				g.drawString("D: Дротик", 20, 70);
				g.drawString("ПРОБЕЛ: Лазер (-1 жизнь)", 20, 95);
				if (lvl > 0) {
					g.setColor(Color.GRAY);
					g.drawString("H: Решение", 20, 120);
				}
			}
		}
	}

	private void drawRec(Graphics2D g) {
		int cx = recX + recW / 2, cy = recY + recH / 2;
		if (win) {
			g.setColor(new Color(42, 255, 42, 80));
			g.fillOval(cx - 60, cy - 60, 120, 120);
		}
		g.setColor(new Color(30, 30, 40));
		g.fillRoundRect(recX, recY, recW, recH, 10, 10);

		g.setColor(win ? Color.GREEN : new Color(100, 100, 150));
		g.setStroke(new BasicStroke(3));
		g.drawOval(cx - 20, cy - 20, 40, 40);

		g.setColor(win ? Color.WHITE : new Color(50, 50, 70));
		g.fillOval(cx - 10, cy - 10, 20, 20);
	}

	private double tRect(double rx, double ry, double dx, double dy, Rectangle r) {
		double tMin = -Double.MAX_VALUE, tMax = Double.MAX_VALUE;
		if (dx != 0) {
			double t1 = (r.x - rx) / dx, t2 = (r.x + r.width - rx) / dx;
			tMin = Math.max(tMin, Math.min(t1, t2));
			tMax = Math.min(tMax, Math.max(t1, t2));
		} else if (rx < r.x || rx > r.x + r.width)
			return -1;

		if (dy != 0) {
			double t1 = (r.y - ry) / dy, t2 = (r.y + r.height - ry) / dy;
			tMin = Math.max(tMin, Math.min(t1, t2));
			tMax = Math.min(tMax, Math.max(t1, t2));
		} else if (ry < r.y || ry > r.y + r.height)
			return -1;

		if (tMax < 0 || tMin > tMax)
			return -1;
		return tMin > 0 ? tMin : tMax;
	}
}