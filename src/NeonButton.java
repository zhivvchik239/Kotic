import javax.swing.*;
import java.awt.*;

public class NeonButton extends JButton {
	private Color bc;

	public NeonButton(String s, Color bc) {
		super(s);
		this.bc = bc;
		setContentAreaFilled(false);
		setFocusPainted(false);
		setBorderPainted(false);
		setFont(new Font("Arial", Font.BOLD, 28));
		setForeground(Color.WHITE);
		setCursor(new Cursor(Cursor.HAND_CURSOR));
		addActionListener(e -> Sound.play("click"));
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		int w = getWidth(), h = getHeight(), cr = 30;

		g2.setColor(new Color(10, 10, 20, 200));
		g2.fillRoundRect(0, 0, w - 1, h - 1, cr, cr);

		for (int i = 0; i < 10; i++) {
			g2.setColor(new Color(bc.getRed(), bc.getGreen(), bc.getBlue(), 15));
			g2.setStroke(new BasicStroke(10 - i));
			g2.drawRoundRect(i / 2, i / 2, w - 1 - i, h - 1 - i, cr, cr);
		}

		g2.setColor(bc);
		g2.setStroke(new BasicStroke(3));
		g2.drawRoundRect(2, 2, w - 5, h - 5, cr, cr);

		FontMetrics fm = g2.getFontMetrics();
		int tx = (w - fm.stringWidth(getText())) / 2;
		int ty = (h - fm.getHeight()) / 2 + fm.getAscent();

		g2.setColor(new Color(bc.getRed(), bc.getGreen(), bc.getBlue(), 150));
		g2.drawString(getText(), tx + 1, ty + 1);

		g2.setColor(Color.WHITE);
		g2.drawString(getText(), tx, ty);

		g2.dispose();
	}
}