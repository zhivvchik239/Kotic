import javax.swing.*;
import java.awt.*;

public class NeonButton extends JButton {
	private Color c;

	public NeonButton(String text, Color c) {
		super(text);
		this.c = c;
		setContentAreaFilled(false);
		setFocusPainted(false);
		setBorderPainted(false);
		setFont(new Font("Arial", Font.BOLD, 28));
		setForeground(Color.WHITE);
		setCursor(new Cursor(Cursor.HAND_CURSOR));
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		int w = getWidth();
		int h = getHeight();
		int arc = 30;

		g2.setColor(new Color(10, 10, 20, 200));
		g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);

		for (int i = 0; i < 10; i++) {
			g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 15));
			g2.setStroke(new BasicStroke(10 - i));
			g2.drawRoundRect(i / 2, i / 2, w - 1 - i, h - 1 - i, arc, arc);
		}

		g2.setColor(c);
		g2.setStroke(new BasicStroke(3));
		g2.drawRoundRect(2, 2, w - 5, h - 5, arc, arc);

		FontMetrics fm = g2.getFontMetrics();
		int tx = (w - fm.stringWidth(getText())) / 2;
		int ty = (h - fm.getHeight()) / 2 + fm.getAscent();

		g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 150));
		g2.drawString(getText(), tx + 1, ty + 1);

		g2.setColor(Color.WHITE);
		g2.drawString(getText(), tx, ty);
		g2.dispose();
	}
}