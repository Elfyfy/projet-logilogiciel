package model;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;

/**
 * Le plombier dessine a la main (aucune image), sur une boite de 30 x 30 pixels.
 */
public final class Plombier {

	private static final Color CASQUE = new Color(250, 200, 0);
	private static final Color TENUE = new Color(45, 125, 140);
	private static final Color PEAU = new Color(240, 190, 150);

	private Plombier() {}

	public static void dessiner(Graphics2D g, int x, int y, long maintenant) {
		int yBase = y;
		y += (int) Math.round(Math.sin(maintenant / 180.0)); // rebond de respiration

		// Ombre au sol
		g.setColor(new Color(0, 0, 0, 80));
		g.fillOval(x + 7, yBase + 26, 16, 4);

		// Bottes et jambes
		g.setColor(new Color(70, 45, 28));
		g.fillRoundRect(x + 8, y + 25, 6, 4, 2, 2);
		g.fillRoundRect(x + 16, y + 25, 6, 4, 2, 2);
		g.setColor(TENUE);
		g.fillRect(x + 9, y + 19, 12, 7);

		// Torse, bras, ceinture, bande reflechissante
		g.fillRoundRect(x + 7, y + 14, 16, 9, 4, 4);
		g.fillRoundRect(x + 4, y + 15, 4, 8, 3, 3);
		g.fillRoundRect(x + 22, y + 15, 4, 7, 3, 3);
		g.setColor(new Color(105, 68, 35));
		g.fillRect(x + 8, y + 21, 14, 2);
		g.setColor(new Color(240, 240, 210));
		g.fillRect(x + 8, y + 17, 14, 1);

		// Cle a molette
		Stroke ancien = g.getStroke();
		g.setStroke(new BasicStroke(2f));
		g.setColor(new Color(190, 195, 205));
		g.drawLine(x + 25, y + 21, x + 27, y + 9);
		g.setStroke(ancien);
		g.fillOval(x + 24, y + 5, 6, 6);

		// Gants
		g.setColor(new Color(235, 125, 35));
		g.fillOval(x + 3, y + 21, 5, 5);
		g.fillOval(x + 22, y + 20, 5, 5);

		// Visage, barbe de quelques jours, yeux, sourire
		g.setColor(PEAU);
		g.fillOval(x + 9, y + 6, 12, 11);
		g.setColor(new Color(60, 40, 30, 70));
		g.fillArc(x + 9, y + 6, 12, 11, 180, 180);
		g.setColor(Color.BLACK);
		g.fillRect(x + 12, y + 10, 2, 2);
		g.fillRect(x + 17, y + 10, 2, 2);
		g.setColor(new Color(130, 60, 50));
		g.drawArc(x + 12, y + 11, 6, 5, 200, 140);

		// Casque de chantier
		g.setColor(CASQUE);
		g.fillArc(x + 8, y + 1, 14, 12, 0, 180);
		g.setColor(CASQUE.darker());
		g.fillRect(x + 7, y + 6, 16, 2); // visiere
	}
}