import java.awt.*;

public class Particle {
	public double x, y, dx, dy;
	public Color c;
	public float life = 1.0f;
	public float maxLife = 1.0f;

	public Particle(double x, double y, Color c) {
		this.x = x;
		this.y = y;
		this.c = c;
		double angle = Math.random() * Math.PI * 2;
		double speed = 2 + Math.random() * 5;
		dx = Math.cos(angle) * speed;
		dy = Math.sin(angle) * speed;
		maxLife = 0.8f + (float) Math.random() * 0.4f;
		life = maxLife;
	}

	public void update() {
		x += dx;
		y += dy;
		dx *= 0.96; // Плавное замедление
		dy *= 0.96;
		life -= 0.015f; // Живут дольше
	}
}