import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.Random;

public class Gen {
	public static void gen(int level, Game game) {
		Random random = new Random();
		game.objects.clear();
		game.mirrors.clear();

		if (level == 1) {
			generateStandard(game, random, level);
		} else if (level == 2) {
			generateSplitterMixer(game, random);
		} else {
			generateStandard(game, random, level);
		}
	}

	private static void generateSplitterMixer(Game game, Random random) {
		boolean isValid = false;
		int attempts = 0;

		while (!isValid && attempts < 300) {
			attempts++;
			game.objects.clear();
			game.mirrors.clear();

			double startX = 100;
			double startY = 200 + random.nextInt(200);

			double m1x = 220 + random.nextInt(60);
			double m1y = 150 + random.nextInt(250);

			double splX = 360 + random.nextInt(60);
			double splY = 150 + random.nextInt(250);

			double mixX = 500 + random.nextInt(60);
			double mixY = 150 + random.nextInt(250);

			double m2x = 640 + random.nextInt(40);
			double m2y = 150 + random.nextInt(250);

			double recX = 710;
			double recY = 100 + random.nextInt(350);

			double[][] points = { { startX, startY }, { m1x, m1y }, { splX, splY }, { mixX, mixY }, { m2x, m2y },
					{ recX, recY } };
			boolean overlap = false;

			for (int i = 0; i < points.length; i++) {
				for (int j = i + 1; j < points.length; j++) {
					if (Math.hypot(points[i][0] - points[j][0], points[i][1] - points[j][1]) < 130) {
						overlap = true;
						break;
					}
				}
				if (overlap)
					break;
			}
			if (overlap)
				continue;

			game.sourceX = (int) startX;
			game.sourceY = (int) startY;
			game.recX = (int) recX;
			game.recY = (int) recY;

			double inAngle1 = Math.atan2(m1y - startY, m1x - startX);
			double outAngle1 = Math.atan2(splY - m1y, splX - m1x);
			double m1Angle = (inAngle1 + outAngle1) / 2.0;

			double inAngle2 = Math.atan2(m2y - mixY, m2x - mixX);
			double outAngle2 = Math.atan2(recY - m2y, recX - m2x);
			double m2Angle = (inAngle2 + outAngle2) / 2.0;

			double splIn = Math.atan2(splY - m1y, splX - m1x);
			double splOut = Math.atan2(mixY - splY, mixX - splX);
			double splAngle = (splIn + splOut) / 2.0;

			Game.Mirror m1 = game.new Mirror(m1x, m1y, 100, m1Angle, false);
			m1.solutionAngle = m1Angle;
			m1.angle += (random.nextDouble() - 0.5) * Math.PI;
			m1.updateCoords();
			game.mirrors.add(m1);
			game.objects.add(m1);

			Game.Splitter spl = game.new Splitter(splX, splY, 100, splAngle);
			spl.angle += (random.nextDouble() - 0.5) * Math.PI;
			spl.updateCoords();
			game.objects.add(spl);

			game.objects.add(game.new Mixer(mixX, mixY));

			Game.Mirror m2 = game.new Mirror(m2x, m2y, 100, m2Angle, false);
			m2.solutionAngle = m2Angle;
			m2.angle += (random.nextDouble() - 0.5) * Math.PI;
			m2.updateCoords();
			game.mirrors.add(m2);
			game.objects.add(m2);

			int decoyCount = 2 + random.nextInt(3);
			int decoysPlaced = 0, decoyAttempts = 0;

			while (decoysPlaced < decoyCount && decoyAttempts < 100) {
				decoyAttempts++;
				double dx = 120 + random.nextInt(560);
				double dy = 100 + random.nextInt(400);
				boolean isOk = true;

				for (Game.Obj o : game.objects) {
					if (Math.hypot(o.x - dx, o.y - dy) < 130) {
						isOk = false;
						break;
					}
				}
				if (Math.hypot(game.sourceX - dx, game.sourceY - dy) < 130)
					isOk = false;
				if (Math.hypot(game.recX - dx, game.recY - dy) < 130)
					isOk = false;

				if (isOk) {
					game.addMirror(dx, dy, 100, random.nextDouble() * Math.PI, false);
					decoysPlaced++;
				}
			}

			for (Game.Mirror m : game.mirrors) {
				if (!m.fixed) {
					m.angle = m.solutionAngle;
					m.updateCoords();
				}
			}
			spl.angle = spl.solutionAngle;
			spl.updateCoords();

			boolean canSolve = false;
			spl.choice = 0;
			game.calc();
			if (game.hitReceiver)
				canSolve = true;

			spl.choice = 1;
			game.calc();
			if (game.hitReceiver)
				canSolve = true;

			if (canSolve) {
				isValid = true;
				for (Game.Mirror m : game.mirrors) {
					if (!m.fixed) {
						m.angle += (random.nextDouble() - 0.5) * Math.PI;
						m.updateCoords();
					}
				}
				spl.angle += (random.nextDouble() - 0.5) * Math.PI;
				spl.updateCoords();
				spl.choice = 1;
			}
		}
		game.calc();
	}

	private static void generateStandard(Game game, Random random, int level) {
		boolean isSolvable = false;
		int attempts = 0;

		while (!isSolvable && attempts < 300) {
			attempts++;
			game.objects.clear();
			game.mirrors.clear();

			game.sourceX = 100;
			game.sourceY = 400 + random.nextInt(100);

			game.recX = 650 + random.nextInt(50);
			game.recY = 100 + random.nextInt(100);

			double targetX = game.recX + 30, targetY = game.recY + 30;

			int bounceCount = 3 + random.nextInt(2);
			ArrayList<double[]> pathPoints = new ArrayList<>();
			pathPoints.add(new double[] { game.sourceX, game.sourceY });

			double stepX = (targetX - game.sourceX) / (bounceCount + 1);

			for (int i = 1; i <= bounceCount; i++) {
				double px = game.sourceX + stepX * i + (random.nextDouble() - 0.5) * 30;
				if (i > 1 && px <= pathPoints.get(i - 1)[0] + 80)
					px = pathPoints.get(i - 1)[0] + 80;
				if (i == bounceCount && px > targetX - 80)
					px = targetX - 80;
				if (px < 150)
					px = 150;
				if (px > 650)
					px = 650;

				double py = (i == 1) ? game.sourceY
						: ((i % 2 == 0) ? (150 + random.nextInt(100)) : (350 + random.nextInt(100)));
				if (py < 100)
					py = 100;
				if (py > 500)
					py = 500;

				pathPoints.add(new double[] { px, py });
			}
			pathPoints.add(new double[] { targetX, targetY });

			ArrayList<Double> angles = new ArrayList<>();
			for (int i = 0; i < bounceCount; i++) {
				double[] prev = pathPoints.get(i), curr = pathPoints.get(i + 1), next = pathPoints.get(i + 2);
				double inAngle = Math.atan2(curr[1] - prev[1], curr[0] - prev[0]);
				double outAngle = Math.atan2(next[1] - curr[1], next[0] - curr[0]);
				angles.add((inAngle + outAngle) / 2.0);
			}

			int fixedIdx = 1 + random.nextInt(bounceCount - 1);
			for (int i = 0; i < bounceCount; i++) {
				boolean isFixed = (i == fixedIdx);
				Game.Mirror m = game.new Mirror(pathPoints.get(i + 1)[0], pathPoints.get(i + 1)[1], 100, angles.get(i),
						isFixed);
				m.solutionAngle = angles.get(i);
				game.mirrors.add(m);
				game.objects.add(m);
			}

			for (Game.Mirror m : game.mirrors) {
				if (!m.fixed) {
					m.angle += (random.nextDouble() - 0.5) * (Math.PI / 1.5);
					m.updateCoords();
				}
			}

			int wallCount = 1 + random.nextInt(1 + level);
			int wallsPlaced = 0, wallAttempts = 0;

			while (wallsPlaced < wallCount && wallAttempts < 100) {
				wallAttempts++;
				int wallW = 40 + random.nextInt(20);
				int wallH = 40 + random.nextInt(20);
				int wallX = 150 + random.nextInt(400);
				int wallY = 100 + random.nextInt(350);

				if (wallX < 80 || wallX + wallW > 720 || wallY < 80 || wallY + wallH > 520)
					continue;

				boolean intersectsPath = false;
				for (int j = 0; j < pathPoints.size() - 1; j++) {
					Line2D.Double seg = new Line2D.Double(pathPoints.get(j)[0], pathPoints.get(j)[1],
							pathPoints.get(j + 1)[0], pathPoints.get(j + 1)[1]);
					if (seg.intersects(wallX - 20, wallY - 20, wallW + 40, wallH + 40)) {
						intersectsPath = true;
						break;
					}
				}
				if (intersectsPath)
					continue;

				boolean isOk = true;
				for (Game.Obj o : game.objects) {
					if (Math.hypot(o.x - (wallX + wallW / 2.0), o.y - (wallY + wallH / 2.0)) < 100) {
						isOk = false;
						break;
					}
				}

				if (isOk) {
					game.addWall(wallX, wallY, wallW, wallH);
					wallsPlaced++;
				}
			}

			int decoyCount = 1 + random.nextInt(level);
			int decoysPlaced = 0, decoyAttempts = 0;

			while (decoysPlaced < decoyCount && decoyAttempts < 100) {
				decoyAttempts++;
				int mirrorX = 150 + random.nextInt(500);
				int mirrorY = 80 + random.nextInt(440);

				if (mirrorX < 80 || mirrorX > 720 || mirrorY < 80 || mirrorY > 520)
					continue;

				boolean intersectsPath = false;
				for (int j = 0; j < pathPoints.size() - 1; j++) {
					Line2D.Double seg = new Line2D.Double(pathPoints.get(j)[0], pathPoints.get(j)[1],
							pathPoints.get(j + 1)[0], pathPoints.get(j + 1)[1]);
					if (seg.ptSegDist(mirrorX, mirrorY) < 100) {
						intersectsPath = true;
						break;
					}
				}
				if (intersectsPath)
					continue;

				boolean isOk = true;
				for (Game.Obj o : game.objects) {
					if (Math.hypot(o.x - mirrorX, o.y - mirrorY) < 120) {
						isOk = false;
						break;
					}
				}

				if (isOk) {
					game.addMirror(mirrorX, mirrorY, 100, random.nextDouble() * Math.PI, false);
					decoysPlaced++;
				}
			}

			for (Game.Mirror m : game.mirrors) {
				if (!m.fixed) {
					m.angle = m.solutionAngle;
					m.updateCoords();
				}
			}
			game.calc();

			if (game.hitReceiver) {
				isSolvable = true;
				for (Game.Mirror m : game.mirrors) {
					if (!m.fixed) {
						m.angle += (random.nextDouble() - 0.5) * (Math.PI / 1.5);
						m.updateCoords();
					}
				}
			}
		}
		game.calc();
	}
}