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

	class Mirror extends Obj {
		double length, angle, solutionAngle;
		double x1, y1, x2, y2;
		boolean fixed;

		Mirror(double cx, double cy, double l, double a, boolean f) {
			x = cx;
			y = cy;
			length = l;
			angle = a;
			solutionAngle = a;
			fixed = f;
			updateCoords();
		}

		void updateCoords() {
			x1 = x - (length / 2) * Math.cos(angle);
			y1 = y - (length / 2) * Math.sin(angle);
			x2 = x + (length / 2) * Math.cos(angle);
			y2 = y + (length / 2) * Math.sin(angle);
		}

		@Override
		public double getT(double rx, double ry, double dx, double dy) {
			double denom = dx * (y2 - y1) - dy * (x2 - x1);
			if (Math.abs(denom) < 1e-6)
				return -1;

			double t = ((x1 - rx) * (y2 - y1) - (y1 - ry) * (x2 - x1)) / denom;
			double u = ((x1 - rx) * dy - (y1 - ry) * dx) / denom;

			if (t > 0.01 && u >= -0.1 && u <= 1.1)
				return t;
			return -1;
		}

		@Override
		public void draw(Graphics2D g) {
			g.setColor(fixed ? new Color(255, 100, 100) : Color.CYAN);
			g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.draw(new Line2D.Double(x1, y1, x2, y2));
			g.setColor(Color.WHITE);
			int r = fixed ? 6 : 8;
			g.fillOval((int) x1 - r, (int) y1 - r, r * 2, r * 2);
			g.fillOval((int) x2 - r, (int) y2 - r, r * 2, r * 2);
		}
	}

	class Wall extends Obj {
		int width, height;

		Wall(int x, int y, int w, int h) {
			this.x = x;
			this.y = y;
			width = w;
			height = h;
		}

		@Override
		public double getT(double rx, double ry, double dx, double dy) {
			return tRect(rx, ry, dx, dy, new Rectangle((int) x, (int) y, width, height));
		}

		@Override
		public void draw(Graphics2D g) {
			g.setColor(new Color(70, 70, 90));
			g.fillRoundRect((int) x, (int) y, width, height, 10, 10);
			g.setColor(new Color(255, 80, 80, 200));
			g.setStroke(new BasicStroke(3));
			g.drawRoundRect((int) x, (int) y, width, height, 10, 10);
			g.setColor(new Color(255, 80, 80, 80));
			g.drawLine((int) x + 5, (int) y + 5, (int) x + width - 5, (int) y + height - 5);
			g.drawLine((int) x + width - 5, (int) y + 5, (int) x + 5, (int) y + height - 5);
		}
	}

	class Splitter extends Obj {
		double length, angle, solutionAngle;
		double x1, y1, x2, y2;
		int choice = 1;
		double glow = 0;

		Splitter(double cx, double cy, double l, double a) {
			x = cx;
			y = cy;
			length = l;
			angle = a;
			solutionAngle = a;
			updateCoords();
		}

		void updateCoords() {
			x1 = x - (length / 2) * Math.cos(angle);
			y1 = y - (length / 2) * Math.sin(angle);
			x2 = x + (length / 2) * Math.cos(angle);
			y2 = y + (length / 2) * Math.sin(angle);
		}

		@Override
		public double getT(double rx, double ry, double dx, double dy) {
			double denom = dx * (y2 - y1) - dy * (x2 - x1);
			if (Math.abs(denom) < 1e-6)
				return -1;

			double t = ((x1 - rx) * (y2 - y1) - (y1 - ry) * (x2 - x1)) / denom;
			double u = ((x1 - rx) * dy - (y1 - ry) * dx) / denom;

			if (t > 0.01 && u >= -0.1 && u <= 1.1)
				return t;
			return -1;
		}

		@Override
		public void draw(Graphics2D g) {
			if (glow > 0) {
				g.setColor(new Color(255, 0, 255, (int) (glow * 100)));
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
			g.drawString(choice == 0 ? "1" : "2", (int) x - 5, (int) y + 6);
		}
	}

	class Mixer extends Obj {
		int radius = 24;
		double glow = 0;
		Color color;

		Mixer(double cx, double cy) {
			x = cx;
			y = cy;
			Color[] colors = { new Color(255, 100, 255), new Color(100, 255, 100), new Color(100, 100, 255),
					new Color(255, 255, 100), new Color(100, 255, 255) };
			color = colors[(int) (Math.random() * colors.length)];
		}

		@Override
		public double getT(double rx, double ry, double dx, double dy) {
			return getIntersectionWithCircle(rx, ry, dx, dy, x, y, radius);
		}

		@Override
		public void draw(Graphics2D g) {
			if (glow > 0) {
				g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (glow * 100)));
				g.fillOval((int) (x - radius - 15), (int) (y - radius - 15), (radius + 15) * 2, (radius + 15) * 2);
			}
			g.setColor(new Color(30, 30, 45));
			g.fillOval((int) (x - radius), (int) (y - radius), radius * 2, radius * 2);
			g.setColor(color);
			g.setStroke(new BasicStroke(4));
			g.drawOval((int) (x - radius), (int) (y - radius), radius * 2, radius * 2);
			g.setColor(Color.WHITE);
			g.setStroke(new BasicStroke(2));
			g.drawLine((int) x - 10, (int) y, (int) x + 10, (int) y);
			g.drawLine((int) x, (int) y - 10, (int) x, (int) y + 10);
			g.fillOval((int) x - 4, (int) y - 4, 8, 8);
		}
	}

	class Ray {
		double x, y, dx, dy;
		Color color;
		int wraps;
		boolean canWin, main;

		Ray(double x, double y, double dx, double dy, Color c, int wraps, boolean canWin, boolean main) {
			this.x = x;
			this.y = y;
			double len = Math.hypot(dx, dy);
			if (len == 0)
				len = 1;
			this.dx = dx / len;
			this.dy = dy / len;
			this.color = c;
			this.wraps = wraps;
			this.canWin = canWin;
			this.main = main;
		}
	}

	class Segment {
		Line2D.Double line;
		Color color;
		boolean main;

		Segment(Line2D.Double l, Color c, boolean main) {
			line = l;
			color = c;
			this.main = main;
		}
	}

	class Particle {
		double x, y, vx, vy, life, maxLife;
		Color color;

		Particle(double x, double y, Color c) {
			this.x = x;
			this.y = y;
			color = c;
			maxLife = 30 + Math.random() * 20;
			life = maxLife;
			double a = Math.random() * Math.PI * 2;
			double s = 2 + Math.random() * 5;
			vx = Math.cos(a) * s;
			vy = Math.sin(a) * s;
		}
	}

	ArrayList<Obj> objects = new ArrayList<>();
	ArrayList<Mirror> mirrors = new ArrayList<>();
	ArrayList<Particle> particles = new ArrayList<>();
	ArrayList<Segment> path = new ArrayList<>();
	ArrayList<Segment> mainPath = new ArrayList<>();

	boolean hitReceiver = false, hitSource = false;
	int sourceX = 100, sourceY = 500, recX = 650, recY = 150, recW = 60, recH = 60;
	boolean dartFlying = false, shooting = false, win = false, over = false;
	int level, lives = 3, time = 90;
	Timer secTimer, animTimer;

	Obj activeObj = null;
	double dragAngle;
	double dartX, dartY;
	int currentSegment = 0;
	double segmentDistance = 0, winAnimation = 0;

	public Game(int l) {
		level = l;
		setBackground(new Color(15, 15, 25));
		setFocusable(true);
		load();

		addMouseListener(new MouseAdapter() {
			public void mousePressed(MouseEvent e) {
				if (win || over)
					return;
				int mx = e.getX(), my = e.getY();

				for (Obj o : objects) {
					if (o instanceof Splitter) {
						Splitter s = (Splitter) o;
						double dc = Math.hypot(mx - s.x, my - s.y);
						double d1 = Math.hypot(mx - s.x1, my - s.y1);
						double d2 = Math.hypot(mx - s.x2, my - s.y2);

						if (dc < 25) {
							s.choice = 1 - s.choice;
							reset();
							Sound.play("click");
							return;
						}
						if (Math.min(d1, d2) < 30) {
							activeObj = s;
							dragAngle = Math.atan2(my - s.y, mx - s.x);
							return;
						}
					}
				}

				if (shooting || dartFlying)
					return;

				for (int i = 0; i < mirrors.size(); i++) {
					Mirror m = mirrors.get(i);
					if (m.fixed)
						continue;
					double dc = Math.hypot(mx - m.x, my - m.y);
					double d1 = Math.hypot(mx - m.x1, my - m.y1);
					double d2 = Math.hypot(mx - m.x2, my - m.y2);

					if (dc < 25) {
						m.angle += Math.PI / 2;
						m.updateCoords();
						if (checkCollision(m)) {
							m.angle -= Math.PI / 2;
							m.updateCoords();
						}
						reset();
						Sound.play("click");
						return;
					}
					if (Math.min(d1, d2) < 30) {
						activeObj = m;
						dragAngle = Math.atan2(my - m.y, mx - m.x);
						return;
					}
				}
			}

			public void mouseReleased(MouseEvent e) {
				activeObj = null;
			}
		});

		addMouseMotionListener(new MouseAdapter() {
			public void mouseDragged(MouseEvent e) {
				if (win || over || activeObj == null)
					return;
				double a = Math.atan2(e.getY() - activeObj.y, e.getX() - activeObj.x);

				if (activeObj instanceof Mirror) {
					Mirror m = (Mirror) activeObj;
					double oldAngle = m.angle;
					m.angle += (a - dragAngle);
					m.updateCoords();
					if (checkCollision(m)) {
						m.angle = oldAngle;
						m.updateCoords();
					} else {
						dragAngle = a;
						reset();
					}
				} else if (activeObj instanceof Splitter) {
					Splitter s = (Splitter) activeObj;
					s.angle += (a - dragAngle);
					s.updateCoords();
					dragAngle = a;
					reset();
				}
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
						secTimer.start();
						reset();
					}
					return;
				}

				if (e.getKeyCode() == KeyEvent.VK_H && level > 0 && !win && !shooting && !dartFlying) {
					for (Mirror m : mirrors) {
						if (!m.fixed) {
							m.angle = m.solutionAngle;
							m.updateCoords();
						}
					}
					for (Obj o : objects) {
						if (o instanceof Splitter) {
							Splitter s = (Splitter) o;
							s.angle = s.solutionAngle;
							s.updateCoords();
							s.choice = 0;
						}
					}
					reset();
					Sound.play("click");
				}

				if (e.getKeyCode() == KeyEvent.VK_D && !win && !shooting && !dartFlying) {
					dartFlying = true;
					currentSegment = 0;
					segmentDistance = 0;
					repaint();
					Sound.play("dart");
				}

				if (e.getKeyCode() == KeyEvent.VK_SPACE && !win && !shooting && !dartFlying) {
					shooting = true;
					lives--;

					if (hitReceiver) {
						win = true;
						secTimer.stop();
						boom(recX + recW / 2.0, recY + recH / 2.0, Color.GREEN);
						if (GameProgress.maxLvl < level + 2)
							GameProgress.maxLvl = level + 2;
						Sound.play("boom");
					} else {
						Sound.play("laser");
						if (hitSource)
							boom(sourceX, sourceY, Color.ORANGE);
						if (lives <= 0) {
							over = true;
							secTimer.stop();
						} else {
							Timer t = new Timer(1000, ev -> {
								shooting = false;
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

		animTimer = new Timer(16, this);
		animTimer.start();

		if (level > 0) {
			secTimer = new Timer(1000, ev -> {
				if (!win && !over && !shooting && !dartFlying) {
					time--;
					if (time <= 0) {
						time = 0;
						over = true;
						secTimer.stop();
					}
					repaint();
				}
			});
			secTimer.start();
		} else {
			secTimer = new Timer(1000, ev -> {
			});
		}
		reset();
	}

	private void load() {
		objects.clear();
		mirrors.clear();
		if (level == 0) {
			sourceX = 100;
			sourceY = 500;
			recX = 650;
			recY = 350;
			addMirror(250, 500, 100, -Math.PI / 4, false);
			addMirror(250, 200, 100, Math.PI / 4, false);
			addMirror(500, 200, 100, -Math.PI / 4, false);
			addMirror(500, 350, 100, Math.PI / 4, false);
			for (Mirror m : mirrors) {
				m.angle += Math.PI / 2;
				m.updateCoords();
			}
		} else {
			Gen.gen(level, this);
		}
	}

	public void addMirror(double x, double y, double l, double a, boolean f) {
		Mirror m = new Mirror(x, y, l, a, f);
		mirrors.add(m);
		objects.add(m);
	}

	public void addWall(int x, int y, int w, int h) {
		objects.add(new Wall(x, y, w, h));
	}

	private boolean checkCollision(Mirror m) {
		Rectangle mRect = new Rectangle((int) (m.x - 50), (int) (m.y - 50), 100, 100);
		if (mRect.x < 0 || mRect.x + 100 > getWidth() || mRect.y < 0 || mRect.y + 100 > getHeight())
			return true;
		if (mRect.intersects(recX - 20, recY - 20, recW + 40, recH + 40))
			return true;
		if (mRect.intersects(sourceX - 30, sourceY - 30, 60, 60))
			return true;

		for (Obj o : objects) {
			if (o == m)
				continue;
			if (o instanceof Mirror) {
				Mirror om = (Mirror) o;
				if (mRect.intersects((int) (om.x - 50), (int) (om.y - 50), 100, 100))
					return true;
			} else if (o instanceof Wall) {
				Wall w = (Wall) o;
				if (mRect.intersects(w.x, w.y, w.width, w.height))
					return true;
			} else if (o instanceof Splitter) {
				Splitter s = (Splitter) o;
				if (mRect.intersects((int) (s.x - 50), (int) (s.y - 50), 100, 100))
					return true;
			} else if (o instanceof Mixer) {
				Mixer mx = (Mixer) o;
				if (mRect.intersects((int) (mx.x - mx.radius), (int) (mx.y - mx.radius), mx.radius * 2, mx.radius * 2))
					return true;
			}
		}
		return false;
	}

	public void calc() {
		path.clear();
		mainPath.clear();
		hitReceiver = false;
		hitSource = false;

		Queue<Ray> q = new LinkedList<>();
		q.add(new Ray(sourceX, sourceY, 1, 0, Color.RED, 0, true, true));
		int count = 0;

		for (Obj o : objects) {
			if (o instanceof Mixer)
				((Mixer) o).glow = 0;
			if (o instanceof Splitter)
				((Splitter) o).glow = 0;
		}

		while (!q.isEmpty() && count < 30) {
			Ray ray = q.poll();
			count++;

			double minT = Double.MAX_VALUE;
			Obj hit = null;
			boolean hitRec = false, hitSrc = false;

			double tRec = tRect(ray.x, ray.y, ray.dx, ray.dy, new Rectangle(recX, recY, recW, recH));
			if (tRec > 0 && tRec < minT) {
				boolean valid = true;
				if (level >= 2 && ray.color.getRed() == Color.RED.getRed()
						&& ray.color.getGreen() == Color.RED.getGreen())
					valid = false;
				if (valid && ray.canWin) {
					minT = tRec;
					hitRec = true;
				}
			}

			boolean first = (Math.abs(ray.x - sourceX) < 1 && Math.abs(ray.y - sourceY) < 1);
			double tSrc = tRect(ray.x, ray.y, ray.dx, ray.dy, new Rectangle(sourceX - 15, sourceY - 15, 30, 30));
			if (!first && tSrc > 0 && tSrc < minT) {
				minT = tSrc;
				hitSrc = true;
				hitRec = false;
				hit = null;
			}

			for (Obj o : objects) {
				double t = o.getT(ray.x, ray.y, ray.dx, ray.dy);
				if (t > 0 && t < minT) {
					minT = t;
					hit = o;
					hitRec = false;
					hitSrc = false;
				}
			}

			if (minT == Double.MAX_VALUE) {
				if (ray.wraps >= 2 || level == 0) {
					path.add(new Segment(new Line2D.Double(ray.x, ray.y, ray.x + ray.dx * 2000, ray.y + ray.dy * 2000),
							ray.color, ray.main));
					break;
				}
				double tX = Double.MAX_VALUE, tY = Double.MAX_VALUE;
				if (ray.dx > 0)
					tX = (800 - ray.x) / ray.dx;
				else if (ray.dx < 0)
					tX = (0 - ray.x) / ray.dx;
				if (ray.dy > 0)
					tY = (600 - ray.y) / ray.dy;
				else if (ray.dy < 0)
					tY = (0 - ray.y) / ray.dy;

				double tEdge = Math.min(Math.abs(tX), Math.abs(tY));
				if (tEdge < 0 || tEdge == Double.MAX_VALUE)
					tEdge = 2000;

				double exitX = ray.x + ray.dx * tEdge;
				double exitY = ray.y + ray.dy * tEdge;
				path.add(new Segment(new Line2D.Double(ray.x, ray.y, exitX, exitY), ray.color, ray.main));

				double nextX = exitX, nextY = exitY;
				if (exitX <= 0.1)
					nextX = 798;
				else if (exitX >= 799.9)
					nextX = 2;
				if (exitY <= 0.1)
					nextY = 598;
				else if (exitY >= 599.9)
					nextY = 2;

				q.add(new Ray(nextX, nextY, ray.dx, ray.dy, ray.color, ray.wraps + 1, ray.canWin, ray.main));
				continue;
			}

			double hitX = ray.x + ray.dx * minT;
			double hitY = ray.y + ray.dy * minT;

			if (hitRec) {
				path.add(new Segment(new Line2D.Double(ray.x, ray.y, recX + recW / 2.0, recY + recH / 2.0), ray.color,
						ray.main));
				hitReceiver = true;
				break;
			}

			if (hitSrc) {
				path.add(new Segment(new Line2D.Double(ray.x, ray.y, sourceX, sourceY), ray.color, ray.main));
				hitSource = true;
				break;
			}

			if (hit instanceof Mixer) {
				Mixer m = (Mixer) hit;
				m.glow = 1.0;
				path.add(new Segment(new Line2D.Double(ray.x, ray.y, hitX, hitY), ray.color, ray.main));
				double nx = hitX + ray.dx * 25;
				double ny = hitY + ray.dy * 25;
				path.add(new Segment(new Line2D.Double(hitX, hitY, nx, ny), m.color, ray.main));
				q.add(new Ray(nx, ny, ray.dx, ray.dy, m.color, ray.wraps, true, ray.main));
			} else if (hit instanceof Mirror) {
				path.add(new Segment(new Line2D.Double(ray.x, ray.y, hitX, hitY), ray.color, ray.main));
				Mirror m = (Mirror) hit;
				double mx = m.x2 - m.x1, my = m.y2 - m.y1;
				double lenSqr = mx * mx + my * my;
				double dot = ray.dx * mx + ray.dy * my;
				double px = (dot / lenSqr) * mx, py = (dot / lenSqr) * my;
				double ndx = 2 * px - ray.dx, ndy = 2 * py - ray.dy;

				q.add(new Ray(hitX + ndx * 2.0, hitY + ndy * 2.0, ndx, ndy, ray.color, ray.wraps, ray.canWin,
						ray.main));
			} else if (hit instanceof Splitter) {
				Splitter s = (Splitter) hit;
				s.glow = 1.0;
				path.add(new Segment(new Line2D.Double(ray.x, ray.y, hitX, hitY), ray.color, ray.main));
				double mx = s.x2 - s.x1, my = s.y2 - s.y1;
				double lenSqr = mx * mx + my * my;
				double dot = ray.dx * mx + ray.dy * my;
				double px = (dot / lenSqr) * mx, py = (dot / lenSqr) * my;
				double ndx = 2 * px - ray.dx, ndy = 2 * py - ray.dy;

				boolean main0 = ray.main && (s.choice == 0);
				boolean canWin0 = ray.canWin && (s.choice == 0);
				q.add(new Ray(hitX + ray.dx * 2.0, hitY + ray.dy * 2.0, ray.dx, ray.dy, ray.color, ray.wraps, canWin0,
						main0));

				boolean main1 = ray.main && (s.choice == 1);
				boolean canWin1 = ray.canWin && (s.choice == 1);
				q.add(new Ray(hitX + ndx * 2.0, hitY + ndy * 2.0, ndx, ndy, ray.color, ray.wraps, canWin1, main1));
			} else if (hit instanceof Wall) {
				path.add(new Segment(new Line2D.Double(ray.x, ray.y, hitX, hitY), ray.color, ray.main));
				break;
			}
		}

		for (Segment s : path) {
			if (s.main)
				mainPath.add(s);
		}
	}

	private void reset() {
		dartFlying = false;
		shooting = false;
		win = false;
		particles.clear();
		winAnimation = 0;
		calc();
		repaint();
	}

	private void boom(double x, double y, Color c) {
		for (int i = 0; i < 50; i++)
			particles.add(new Particle(x, y, Math.random() > 0.5 ? c : Color.WHITE));
	}

	private double getIntersectionWithCircle(double rx, double ry, double dx, double dy, double cx, double cy,
			double r) {
		double ox = rx - cx;
		double oy = ry - cy;
		double b = 2 * (dx * ox + dy * oy);
		double c = ox * ox + oy * oy - r * r;
		double disc = b * b - 4 * c;
		if (disc < 0)
			return -1;

		double t1 = (-b - Math.sqrt(disc)) / 2;
		double t2 = (-b + Math.sqrt(disc)) / 2;
		if (t1 > 0.01)
			return t1;
		if (t2 > 0.01)
			return t2;
		return -1;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		boolean needsRepaint = false;
		for (Obj o : objects) {
			if (o instanceof Mixer) {
				Mixer m = (Mixer) o;
				if (m.glow > 0) {
					m.glow -= 0.05;
					needsRepaint = true;
				}
			} else if (o instanceof Splitter) {
				Splitter s = (Splitter) o;
				if (s.glow > 0) {
					s.glow -= 0.05;
					needsRepaint = true;
				}
			}
		}

		if (dartFlying && !mainPath.isEmpty()) {
			double speed = 10.0, dist = speed;
			while (dist > 0 && currentSegment < mainPath.size()) {
				Line2D.Double l = mainPath.get(currentSegment).line;
				double l2 = l.getP1().distance(l.getP2());
				double rem = l2 - segmentDistance;
				if (dist < rem) {
					segmentDistance += dist;
					dist = 0;
				} else {
					dist -= rem;
					currentSegment++;
					segmentDistance = 0;
				}
			}
			if (currentSegment < mainPath.size()) {
				Line2D.Double l = mainPath.get(currentSegment).line;
				double p = segmentDistance / l.getP1().distance(l.getP2());
				dartX = l.x1 + (l.x2 - l.x1) * p;
				dartY = l.y1 + (l.y2 - l.y1) * p;
			} else {
				dartFlying = false;
				if (hitSource)
					boom(sourceX, sourceY, Color.ORANGE);
				else if (hitReceiver)
					boom(recX + recW / 2.0, recY + recH / 2.0, Color.GREEN);
			}
			needsRepaint = true;
		}

		if (!particles.isEmpty()) {
			for (int i = particles.size() - 1; i >= 0; i--) {
				Particle p = particles.get(i);
				p.x += p.vx;
				p.y += p.vy;
				p.vx *= 0.92;
				p.vy *= 0.92;
				p.life--;
				if (p.life <= 0)
					particles.remove(i);
			}
			needsRepaint = true;
		}

		if (win && winAnimation < 1.0) {
			winAnimation += 0.03;
			needsRepaint = true;
		}
		if (needsRepaint)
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
		for (Obj o : objects)
			o.draw(g2);

		g2.setColor(Color.YELLOW);
		g2.fillOval(sourceX - 10, sourceY - 10, 20, 20);
		g2.setColor(Color.WHITE);
		g2.setStroke(new BasicStroke(2));
		g2.drawOval(sourceX - 12, sourceY - 12, 24, 24);

		if (dartFlying && !mainPath.isEmpty()) {
			for (Segment s : path) {
				if (s.main) {
					g2.setColor(new Color(s.color.getRed(), s.color.getGreen(), s.color.getBlue(), 150));
					g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10,
							new float[] { 10, 10 }, 0));
				} else {
					g2.setColor(new Color(s.color.getRed(), s.color.getGreen(), s.color.getBlue(), 60));
					g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10,
							new float[] { 5, 5 }, 0));
				}
				g2.draw(s.line);
			}
			g2.setColor(Color.ORANGE);
			g2.fillOval((int) dartX - 8, (int) dartY - 8, 16, 16);
			g2.setColor(Color.WHITE);
			g2.drawOval((int) dartX - 8, (int) dartY - 8, 16, 16);
		} else if (shooting) {
			for (Segment s : path) {
				if (win) {
					if (s.main) {
						g2.setColor(new Color(42, 255, 42, 100));
						g2.setStroke(new BasicStroke(14, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
						g2.draw(s.line);
						g2.setColor(s.color);
						g2.setStroke(new BasicStroke(6));
						g2.draw(s.line);
					} else {
						g2.setColor(new Color(255, 0, 0, 60));
						g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10,
								new float[] { 5, 5 }, 0));
						g2.draw(s.line);
					}
				} else {
					if (s.main) {
						g2.setColor(s.color);
						g2.setStroke(new BasicStroke(6));
						g2.draw(s.line);
						g2.setColor(Color.WHITE);
						g2.setStroke(new BasicStroke(2));
						g2.draw(s.line);
					} else {
						g2.setColor(new Color(s.color.getRed(), s.color.getGreen(), s.color.getBlue(), 60));
						g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10,
								new float[] { 5, 5 }, 0));
						g2.draw(s.line);
					}
				}
			}
		}

		for (Particle p : particles) {
			float a = (float) (p.life / p.maxLife);
			g2.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), (int) (a * 255)));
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
		if (level > 0) {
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
			if (!dartFlying && !shooting) {
				g.drawString("D: Дротик", 20, 70);
				g.drawString("ПРОБЕЛ: Лазер", 20, 95);
				if (level > 0) {
					g.setColor(Color.GRAY);
					g.drawString("H: Решение", 20, 120);
				}
				if (level == 2) {
					g.setColor(Color.PINK);
					g.drawString("Клик по расщепителю меняет путь", 20, 145);
					g.setColor(Color.ORANGE);
					g.drawString("Приемник принимает ТОЛЬКО цветной луч!", 20, 170);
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
		if (level == 2)
			g.setColor(Color.ORANGE);
		else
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