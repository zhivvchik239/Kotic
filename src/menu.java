import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class menu extends JFrame {
	public BufferedImage backgroundImage;

	menu() {
		try {
			backgroundImage = ImageIO.read(new File("src/phon.png"));
		} catch (Exception exception) {
			System.out.println("Нет картинки phon.png");
			throw new RuntimeException(exception);
		}

		setSize(800, 600);
		setTitle("Эхо света");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setResizable(false);
		setLocationRelativeTo(null);

		JPanel mainPanel = new JPanel() {
			@Override
			protected void paintComponent(Graphics graphics) {
				super.paintComponent(graphics);
				if (backgroundImage != null) {
					graphics.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
				}
			}
		};

		mainPanel.setLayout(null);
		setContentPane(mainPanel);

		NeonButton playButton = new NeonButton("ИГРАТЬ", new Color(255, 42, 42));
		playButton.setBounds(250, 100, 300, 80);
		playButton.addActionListener(event -> {
			dispose();
			new LevelSelect();
		});
		mainPanel.add(playButton);

		NeonButton settingsButton = new NeonButton("НАСТРОЙКИ", new Color(42, 255, 255));
		settingsButton.setBounds(250, 250, 300, 80);
		settingsButton.addActionListener(event -> {
			JFrame settingsFrame = new JFrame("Настройки");
			settingsFrame.setSize(300, 200);
			settingsFrame.setLocationRelativeTo(null);
			settingsFrame.setVisible(true);
		});
		mainPanel.add(settingsButton);

		NeonButton exitButton = new NeonButton("ВЫХОД", new Color(42, 255, 42));
		exitButton.setBounds(250, 400, 300, 80);
		exitButton.addActionListener(event -> System.exit(0));
		mainPanel.add(exitButton);

		setVisible(true);
	}

	public static void main(String[] args) {
		new menu();
	}
}