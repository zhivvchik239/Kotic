import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LevelSelect extends JFrame implements ActionListener {
	int[] x = { 100, 220, 340, 460, 580, 700, 650, 500, 350, 200 };
	int[] y = { 500, 550, 450, 500, 400, 300, 150, 200, 150, 100 };

	String[] n = { "1. Обучающий", "2. Стены", "3. Смесители", "4. Линзы", "5. Алмаз", "6. Лабиринт", "7. Хаос",
			"8. Пустота", "9. Синтез", "10. Эхо" };

	double t = 0;
	Timer tm;
	JPanel p;

	public LevelSelect() {
		setTitle("Выбор уровня");
		setSize(900, 700);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setResizable(false);

		p = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2 = (Graphics2D) g;
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

				g2.setColor(new Color(15, 15, 25));
				g2.fillRect(0, 0, getWidth(), getHeight());

				g2.setColor(Color.WHITE);
				g2.setFont(new Font("Arial", Font.BOLD, 30));
				g2.drawString("Выбор уровня", 350, 50);

				g2.setColor(new Color(50, 50, 70));
				g2.setStroke(new BasicStroke(4));
				for (int i = 0; i < x.length - 1; i++) {
					g2.drawLine(x[i], y[i], x[i + 1], y[i + 1]);
				}

				for (int i = 0; i < x.length; i++) {
					int r = 25;
					boolean isCurrent = (i == GameProgress.maxLvl - 1);
					boolean isCompleted = (i < GameProgress.maxLvl - 1);

					if (isCompleted) {
// Пройденные уровни мигают зеленым
						int a = (int) (30 + Math.sin(t + i) * 30);
						g2.setColor(new Color(42, 255, 42, Math.max(10, a)));
						g2.fillOval(x[i] - r - 15, y[i] - r - 15, (r + 15) * 2, (r + 15) * 2);

						g2.setColor(Color.GREEN);
						g2.fillOval(x[i] - r, y[i] - r, r * 2, r * 2);

						g2.setColor(Color.BLACK);
						g2.setFont(new Font("Arial", Font.BOLD, 16));
						g2.drawString(String.valueOf(i + 1), x[i] - 5, y[i] + 5);
					} else if (isCurrent) {
// Текущий уровень мигает голубым
						int a = (int) (30 + Math.sin(t + i) * 30);
						g2.setColor(new Color(42, 255, 255, Math.max(10, a)));
						g2.fillOval(x[i] - r - 15, y[i] - r - 15, (r + 15) * 2, (r + 15) * 2);

						g2.setColor(Color.CYAN);
						g2.fillOval(x[i] - r, y[i] - r, r * 2, r * 2);

						g2.setColor(Color.WHITE);
						g2.fillOval(x[i] - 5, y[i] - 15, 10, 10);

						g2.setColor(Color.BLACK);
						g2.setFont(new Font("Arial", Font.BOLD, 16));
						g2.drawString(String.valueOf(i + 1), x[i] - 5, y[i] + 5);
					} else {
// Закрытые уровни
						g2.setColor(new Color(40, 40, 50));
						g2.fillOval(x[i] - r, y[i] - r, r * 2, r * 2);
						g2.setColor(Color.GRAY);
						g2.setStroke(new BasicStroke(3));
						g2.drawRect(x[i] - 10, y[i] - 5, 20, 15);
						g2.drawArc(x[i] - 7, y[i] - 15, 14, 15, 0, 180);
					}

					g2.setColor(isCurrent ? Color.WHITE : Color.GRAY);
					g2.setFont(new Font("Arial", Font.BOLD, 12));
					g2.drawString(n[i], x[i] - 40, y[i] + 45);
				}
			}
		};

		p.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				for (int i = 0; i < x.length; i++) {
					if (Math.hypot(e.getX() - x[i], e.getY() - y[i]) < 30) {
// ЗАПРЕЩАЕМ ЗАХОДИТЬ В ПРОЙДЕННЫЕ И ЗАКРЫТЫЕ УРОВНИ
						if (i == GameProgress.maxLvl - 1) {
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

		tm = new Timer(50, this);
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
