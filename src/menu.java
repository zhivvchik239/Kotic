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

		JPanel pn = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				if (bg != null) {
					g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
				}
			}
		};

		pn.setLayout(null);
		setContentPane(pn);

		NeonButton pb = new NeonButton("ИГРАТЬ", new Color(255, 42, 42));
		pb.setBounds(250, 100, 300, 80);
		pb.addActionListener(e -> {
			dispose();
			new LevelSelect();
		});
		pn.add(pb);

		NeonButton sb = new NeonButton("НАСТРОЙКИ", new Color(42, 255, 255));
		sb.setBounds(250, 250, 300, 80);
		sb.addActionListener(e -> {
			JFrame f = new JFrame("Настройки");
			f.setSize(300, 200);
			f.setLocationRelativeTo(null);
			f.setVisible(true);
		});
		pn.add(sb);

		NeonButton eb = new NeonButton("ВЫХОД", new Color(42, 255, 42));
		eb.setBounds(250, 400, 300, 80);
		eb.addActionListener(e -> System.exit(0));
		pn.add(eb);

		setVisible(true);
	}

	public static void main(String[] args) {
		new menu();
	}
}