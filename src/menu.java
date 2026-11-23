import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class menu extends JFrame {
	public BufferedImage bg;

	menu() {
		try {
			bg = ImageIO.read(new File("src/phon.png"));
		} catch (Exception e) {
			System.out.println("Нет картинки phon.png");
			throw new RuntimeException(e);
		}

		setSize(800, 600);
		setTitle("Эхо света");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setResizable(false);
		setLocationRelativeTo(null);

		JPanel p = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				if (bg != null) {
					g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
				}
			}
		};

		p.setLayout(null);
		setContentPane(p);

		NeonButton b1 = new NeonButton("ИГРАТЬ", new Color(255, 42, 42));
		b1.setBounds(250, 100, 300, 80);
		b1.addActionListener(e -> {
			dispose();
			new LevelSelect();
		});
		p.add(b1);

		NeonButton b2 = new NeonButton("НАСТРОЙКИ", new Color(42, 255, 255));
		b2.setBounds(250, 250, 300, 80);
		b2.addActionListener(e -> {
			JFrame f = new JFrame("Настройки");
			f.setSize(300, 200);
			f.setLocationRelativeTo(null);
			f.setVisible(true);
		});
		p.add(b2);

		NeonButton b3 = new NeonButton("ВЫХОД", new Color(42, 255, 42));
		b3.setBounds(250, 400, 300, 80);
		b3.addActionListener(e -> System.exit(0));
		p.add(b3);

		setVisible(true);
	}

	public static void main(String[] args) {
		new menu();
	}
}