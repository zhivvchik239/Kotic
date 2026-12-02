import javax.swing.*;
import java.awt.*;

public class NeonButton extends JButton {
	private Color buttonColor;

	public NeonButton(String text, Color buttonColor) {
		super(text);
		this.buttonColor = buttonColor;
		setContentAreaFilled(false);
		setFocusPainted(false);
		setBorderPainted(false);
		setFont(new Font("Arial", Font.BOLD, 28));
		setForeground(Color.WHITE);
		setCursor(new Cursor(Cursor.HAND_CURSOR));

		addActionListener(event -> Sound.play("click"));
	}

	@Override
	protected void paintComponent(Graphics graphics) {
		Graphics2D graphics2D = (Graphics2D) graphics.create();
		graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		int width = getWidth();
		int height = getHeight();
		int cornerRadius = 30;

		graphics2D.setColor(new Color(10, 10, 20, 200));
		graphics2D.fillRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);

		for (int layer = 0; layer < 10; layer++) {
			graphics2D.setColor(new Color(buttonColor.getRed(), buttonColor.getGreen(), buttonColor.getBlue(), 15));
			graphics2D.setStroke(new BasicStroke(10 - layer));
			graphics2D.drawRoundRect(layer / 2, layer / 2, width - 1 - layer, height - 1 - layer, cornerRadius,
					cornerRadius);
		}

		graphics2D.setColor(buttonColor);
		graphics2D.setStroke(new BasicStroke(3));
		graphics2D.drawRoundRect(2, 2, width - 5, height - 5, cornerRadius, cornerRadius);

		FontMetrics fontMetrics = graphics2D.getFontMetrics();
		int textX = (width - fontMetrics.stringWidth(getText())) / 2;
		int textY = (height - fontMetrics.getHeight()) / 2 + fontMetrics.getAscent();

		graphics2D.setColor(new Color(buttonColor.getRed(), buttonColor.getGreen(), buttonColor.getBlue(), 150));
		graphics2D.drawString(getText(), textX + 1, textY + 1);

		graphics2D.setColor(Color.WHITE);
		graphics2D.drawString(getText(), textX, textY);

		graphics2D.dispose();
	}
}