import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.util.Random;

public class LevelSelect extends JFrame implements ActionListener {
	// Координаты для созвездия (похоже на Ковш/Медведицу)
	int[] x = { 150, 280, 400, 500, 650, 720, 600, 450, 300, 150 };
	int[] y = { 450, 520, 400, 480, 380, 250, 150, 200, 150, 250 };
	String[] n = { "1. Обучающий", "2. Стены", "3. Призмы", "4. Линзы", "5. Алмаз", "6. Лабиринт", "7. Хаос",
			"8. Пустота", "9. Синтез", "10. Эхо" };

	double t = 0;
	Timer tm;
	JPanel p;
	int[][] st = new int[100][2];

	public LevelSelect() {
		GameProgress.load();
		setTitle("Эхо света - Выбор уровня");
		setSize(900, 700);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setResizable(false);

		Random r = new Random();
		for (int i = 0; i < 100; i++) {
			st[i][0] = r.nextInt(900);
			st[i][1] = r.nextInt(700);
		}

		p = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2 = (Graphics2D) g;
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

				g2.setColor(new Color(10, 10, 20));
				g2.fillRect(0, 0, getWidth(), getHeight());

				// Звездная пыль на фоне
				for (int i = 0; i < st.length; i++) {
					int al = (int) (50 + Math.sin(t + i) * 50);
					g2.setColor(new Color(255, 255, 255, Math.max(0, al)));
					g2.fillOval(st[i][0], st[i][1], 2, 2);
				}

				boolean finished = GameProgress.lv > 10;

				g2.setColor(finished ? new Color(255, 215, 0) : Color.WHITE);
				g2.setFont(new Font("Arial", Font.BOLD, 30));
				g2.drawString(finished ? "СОЗВЕЗДИЕ ВОССТАНОВЛЕНО" : "Выбор уровня", finished ? 240 : 350, 60);

				// Рисуем линии созвездия
				for (int i = 0; i < x.length - 1; i++) {
					if (finished) {
						// Сплошная золотая линия, если все пройдено
						g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
						g2.setColor(new Color(255, 215, 0, 150));
						g2.draw(new Line2D.Double(x[i], y[i], x[i + 1], y[i + 1]));
						g2.setStroke(new BasicStroke(2));
						g2.setColor(new Color(255, 255, 200));
						g2.draw(new Line2D.Double(x[i], y[i], x[i + 1], y[i + 1]));
					} else {
						// Пунктирная линия, пока не пройдено
						g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10,
								new float[] { 10, 10 }, 0));
						g2.setColor(new Color(100, 100, 150, 150));
						g2.draw(new Line2D.Double(x[i], y[i], x[i + 1], y[i + 1]));
					}
				}

				// Рисуем сами звезды (уровни)
				for (int i = 0; i < x.length; i++) {
					int r = 25;
					boolean cur = (i == GameProgress.lv - 1);
					boolean cmp = (i < GameProgress.lv - 1);

					if (cmp) {
						g2.setColor(finished ? new Color(255, 215, 0, 100) : new Color(42, 255, 42, 50));
						g2.fillOval(x[i] - r - 10, y[i] - r - 10, (r + 10) * 2, (r + 10) * 2);

						g2.setColor(finished ? new Color(255, 215, 0) : new Color(42, 255, 42));
						g2.fillOval(x[i] - r, y[i] - r, r * 2, r * 2);

						g2.setColor(Color.BLACK);
						g2.setFont(new Font("Arial", Font.BOLD, 16));
						g2.drawString(String.valueOf(i + 1), x[i] - 5, y[i] + 5);
					} else if (cur) {
						int pl = (int) (Math.sin(t * 2) * 10);
						g2.setColor(new Color(42, 255, 255, 80));
						g2.fillOval(x[i] - r - 15 - pl, y[i] - r - 15 - pl, (r + 15 + pl) * 2, (r + 15 + pl) * 2);
						g2.setColor(Color.CYAN);
						g2.fillOval(x[i] - r, y[i] - r, r * 2, r * 2);
						g2.setColor(Color.BLACK);
						g2.setFont(new Font("Arial", Font.BOLD, 16));
						g2.drawString(String.valueOf(i + 1), x[i] - 5, y[i] + 5);
					} else {
						g2.setColor(new Color(30, 30, 40));
						g2.fillOval(x[i] - r, y[i] - r, r * 2, r * 2);
						g2.setColor(Color.GRAY);
						g2.setStroke(new BasicStroke(2));
						g2.drawOval(x[i] - r, y[i] - r, r * 2, r * 2);
						g2.drawRect(x[i] - 8, y[i] - 2, 16, 12);
						g2.drawArc(x[i] - 6, y[i] - 10, 12, 12, 0, 180);
					}

					g2.setColor(
							cur ? Color.WHITE : (cmp ? (finished ? new Color(255, 215, 0) : Color.GREEN) : Color.GRAY));
					g2.setFont(new Font("Arial", Font.BOLD, 12));
					g2.drawString(n[i], x[i] - 40, y[i] + 45);
				}

				// Если всё пройдено, рисуем красивую плашку с благодарностью
				if (finished) {
					g2.setColor(new Color(255, 215, 0, 20));
					g2.fillRoundRect(200, 580, 500, 60, 20, 20);
					g2.setColor(new Color(255, 215, 0, 200));
					g2.setFont(new Font("Arial", Font.ITALIC, 20));
					g2.drawString("Свет вернулся в мир. Спасибо за игру!", 250, 615);
				}

				// Кнопка сброса
				g2.setColor(new Color(100, 30, 30));
				g2.fillRoundRect(20, 600, 200, 50, 15, 15);
				g2.setColor(Color.WHITE);
				g2.setFont(new Font("Arial", Font.BOLD, 16));
				g2.drawString("СБРОСИТЬ ПРОГРЕСС", 35, 630);
			}
		};

		p.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				if (e.getX() > 20 && e.getX() < 220 && e.getY() > 600 && e.getY() < 650) {
					GameProgress.lv = 1;
					GameProgress.save();
					Sound.play("click");
					repaint();
					return;
				}
				for (int i = 0; i < x.length; i++) {
					if (Math.hypot(e.getX() - x[i], e.getY() - y[i]) < 30) {
						if (i <= GameProgress.lv - 1) {
							Sound.play("click");
							dispose();
							tm.stop();
							JFrame f = new JFrame("Уровень " + (i + 1));
							f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
							f.setSize(800, 600);
							f.setResizable(false);
							f.setLocationRelativeTo(null);
							f.add(new Game(i));
							f.setVisible(true);
							return;
						}
					}
				}
			}
		});

		add(p);

		tm = new Timer(30, this);
		tm.start();

		setVisible(true);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		t += 0.1;
		if (t > Math.PI * 2)
			t -= Math.PI * 2;
		p.repaint();
	}
}