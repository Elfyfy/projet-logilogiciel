package model;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/**
 * Ecrou de plomberie en laiton, dessine a la main (aucune image) sur une case de 30 x 30 px.
 * Il flotte doucement, et un reflet brille de temps en temps.
 */
public final class Ecrou {

	private static final Color LAITON_CLAIR = new Color(255, 228, 135);
	private static final Color LAITON = new Color(216, 162, 52);
	private static final Color LAITON_SOMBRE = new Color(128, 80, 22);
	private static final Color CONTOUR = new Color(84, 50, 12);

	private Ecrou() {}

	/**
	 * @param x, y        coin haut-gauche de la case
	 * @param maintenant  System.currentTimeMillis() (pour l'animation)
	 * @param decalage    nombre propre a la case (ex : l * 7 + c * 13) pour que les ecrous ne brillent pas tous en meme temps
	 */
	public static void dessiner(Graphics2D g, int x, int y, long maintenant, int decalage) {
		Object ancienAA = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		Stroke ancienTrait = g.getStroke();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		double t = maintenant + decalage * 97L;
		double flotte = Math.sin(t / 420.0) * 1.4;
		double cx = x + 15;
		double cy = y + 14.5 + flotte;

		// Ombre au sol : plus grande quand l'ecrou est bas
		double largeurOmbre = 15 + flotte * 1.2;
		g.setColor(new Color(0, 0, 0, 80));
		g.fill(new Ellipse2D.Double(x + 15 - largeurOmbre / 2, y + 24, largeurOmbre, 4));

		// Hexagone : 6 facettes biseautees, eclairees depuis en haut a gauche
		double rExt = 10.5;
		double rInt = 7.5;
		double lumiere = Math.toRadians(-135);
		for (int k = 0; k < 6; k++) {
			double a1 = Math.toRadians(-90 + k * 60);
			double a2 = Math.toRadians(-90 + (k + 1) * 60);
			double normale = (a1 + a2) / 2;
			double eclat = 0.5 + 0.5 * Math.cos(normale - lumiere);
			Path2D facette = new Path2D.Double();
			facette.moveTo(cx + Math.cos(a1) * rExt, cy + Math.sin(a1) * rExt);
			facette.lineTo(cx + Math.cos(a2) * rExt, cy + Math.sin(a2) * rExt);
			facette.lineTo(cx + Math.cos(a2) * rInt, cy + Math.sin(a2) * rInt);
			facette.lineTo(cx + Math.cos(a1) * rInt, cy + Math.sin(a1) * rInt);
			facette.closePath();
			g.setColor(melanger(LAITON_SOMBRE, LAITON_CLAIR, eclat));
			g.fill(facette);
		}

		// Face du dessus (degrade laiton)
		Path2D dessus = hexagone(cx, cy, rInt);
		g.setPaint(new GradientPaint((float) (cx - 7), (float) (cy - 7), LAITON_CLAIR,
				(float) (cx + 7), (float) (cy + 7), LAITON));
		g.fill(dessus);

		// Contours
		g.setStroke(new BasicStroke(1f));
		g.setColor(CONTOUR);
		g.draw(hexagone(cx, cy, rExt));
		g.setColor(new Color(CONTOUR.getRed(), CONTOUR.getGreen(), CONTOUR.getBlue(), 120));
		g.draw(dessus);

		// Trou taraude : anneau, fond sombre et filetage
		g.setColor(new Color(255, 240, 170, 200));
		g.fill(new Ellipse2D.Double(cx - 5.2, cy - 5.2, 10.4, 10.4));
		g.setPaint(new GradientPaint((float) (cx - 4), (float) (cy - 4), new Color(28, 22, 18),
				(float) (cx + 4), (float) (cy + 4), new Color(78, 58, 32)));
		g.fill(new Ellipse2D.Double(cx - 4.2, cy - 4.2, 8.4, 8.4));
		g.setStroke(new BasicStroke(1f));
		g.setColor(new Color(200, 158, 72));
		g.draw(new java.awt.geom.Arc2D.Double(cx - 3, cy - 3, 6, 6, -55, 110, java.awt.geom.Arc2D.OPEN));
		g.setColor(new Color(120, 82, 30));
		g.draw(new java.awt.geom.Arc2D.Double(cx - 1.6, cy - 1.6, 3.2, 3.2, -55, 110, java.awt.geom.Arc2D.OPEN));

		// Petit reflet fixe sur l'angle haut-gauche
		g.setColor(new Color(255, 255, 255, 150));
		g.fill(new Ellipse2D.Double(cx - 6.5, cy - 7.5, 3.5, 1.6));

		// Etincelle qui passe de temps en temps (toutes les ~2,4 s)
		double phase = (t % 2400) / 2400.0;
		if (phase < 0.3) {
			double r = 4.5 * Math.sin(phase / 0.3 * Math.PI);
			etoile(g, cx - 5, cy - 6, r);
		}

		g.setStroke(ancienTrait);
		if (ancienAA != null) g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, ancienAA);
	}

	/**
	 * Petit eclat dore quand on ramasse un ecrou (p va de 0 a 1 sur ~400 ms).
	 * Optionnel : a appeler a l'endroit ou le joueur vient de le recuperer.
	 */
	public static void dessinerEclat(Graphics2D g, int x, int y, double p) {
		p = Math.max(0, Math.min(1, p));
		Object ancienAA = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		Stroke ancienTrait = g.getStroke();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		int alpha = (int) (255 * (1 - p));
		double cx = x + 15, cy = y + 15;
		g.setStroke(new BasicStroke(2f));
		g.setColor(new Color(255, 230, 120, alpha));
		double r = 3 + p * 11;
		g.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
		g.setStroke(new BasicStroke(1.5f));
		for (int k = 0; k < 8; k++) {
			double a = k * Math.PI / 4;
			double r1 = 5 + p * 5;
			double r2 = 8 + p * 6;
			g.draw(new java.awt.geom.Line2D.Double(cx + Math.cos(a) * r1, cy + Math.sin(a) * r1,
					cx + Math.cos(a) * r2, cy + Math.sin(a) * r2));
		}
		g.setStroke(ancienTrait);
		if (ancienAA != null) g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, ancienAA);
	}

	private static Path2D hexagone(double cx, double cy, double r) {
		Path2D p = new Path2D.Double();
		for (int k = 0; k < 6; k++) {
			double a = Math.toRadians(-90 + k * 60);
			if (k == 0) p.moveTo(cx + Math.cos(a) * r, cy + Math.sin(a) * r);
			else p.lineTo(cx + Math.cos(a) * r, cy + Math.sin(a) * r);
		}
		p.closePath();
		return p;
	}

	private static void etoile(Graphics2D g, double cx, double cy, double r) {
		g.setColor(Color.WHITE);
		Path2D p = new Path2D.Double();
		p.moveTo(cx, cy - r);
		p.lineTo(cx + r * 0.22, cy - r * 0.22);
		p.lineTo(cx + r, cy);
		p.lineTo(cx + r * 0.22, cy + r * 0.22);
		p.lineTo(cx, cy + r);
		p.lineTo(cx - r * 0.22, cy + r * 0.22);
		p.lineTo(cx - r, cy);
		p.lineTo(cx - r * 0.22, cy - r * 0.22);
		p.closePath();
		g.fill(p);
	}

	private static Color melanger(Color a, Color b, double t) {
		t = Math.max(0, Math.min(1, t));
		return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),
				(int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
				(int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
	}
}
