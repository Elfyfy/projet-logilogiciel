package model;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Stroke;

/**
 * Personnages dessines a la main (aucune image), sur une boite de 30 x 30 pixels.
 * Pour les cinematiques, on applique simplement g.scale(...) avant d'appeler dessiner().
 */
public final class Plombier {

	public enum Type { HEROS, PERE, GRAND_PERE, RIVAL }

	private Plombier() {}

	public static void dessiner(Graphics2D g, int x, int y, long maintenant, Type type) {
		// Valeurs par defaut = le heros
		Color casque = new Color(250, 200, 0);
		Color tenue = new Color(45, 125, 140);
		Color tenueSombre = new Color(28, 88, 102);
		Color bottes = new Color(70, 45, 28);
		Color cle = new Color(190, 195, 205);
		Color gants = new Color(235, 125, 35);
		Color peau = new Color(240, 190, 150);
		int alphaBarbe = 70;
		boolean barbeBlanche = false, lunettes = false, lunettesNoires = false, chiffre2 = false;

		switch (type) {
		case PERE:
			casque = new Color(235, 235, 235);
			tenue = new Color(140, 95, 50);
			tenueSombre = new Color(98, 64, 30);
			alphaBarbe = 150;
			break;
		case GRAND_PERE:
			casque = null;
			tenue = new Color(45, 65, 120);
			tenueSombre = new Color(30, 45, 90);
			cle = new Color(255, 200, 40); // la fameuse cle dorée
			gants = new Color(215, 195, 165);
			barbeBlanche = true;
			lunettes = true;
			break;
		case RIVAL:
			casque = new Color(45, 45, 55);
			tenue = new Color(40, 40, 52);
			tenueSombre = new Color(25, 25, 35);
			bottes = new Color(20, 20, 24);
			cle = new Color(150, 35, 45);
			gants = new Color(30, 30, 30);
			peau = new Color(225, 205, 185);
			lunettesNoires = true;
			chiffre2 = true;
			alphaBarbe = 0;
			break;
		default:
			break;
		}

		// Petit rebond de respiration
		int yBase = y;
		y += (int) Math.round(Math.sin(maintenant / 180.0));

		// Ombre au sol
		g.setColor(new Color(0, 0, 0, 80));
		g.fillOval(x + 7, yBase + 26, 16, 4);

		// Bottes
		g.setColor(bottes);
		g.fillRoundRect(x + 8, y + 25, 6, 4, 2, 2);
		g.fillRoundRect(x + 16, y + 25, 6, 4, 2, 2);

		// Jambes
		g.setColor(tenue);
		g.fillRect(x + 9, y + 19, 12, 7);
		g.setColor(tenueSombre);
		g.drawLine(x + 15, y + 22, x + 15, y + 25);

		// Torse
		g.setColor(tenue);
		g.fillRoundRect(x + 7, y + 14, 16, 9, 4, 4);
		if (type == Type.HEROS || type == Type.PERE) {
			g.setColor(new Color(240, 240, 210)); // bande reflechissante
			g.fillRect(x + 8, y + 17, 14, 1);
			g.fillRect(x + 9, y + 24, 12, 1);
		}
		if (type == Type.GRAND_PERE) {
			g.setColor(tenueSombre); // bretelles
			g.fillRect(x + 10, y + 14, 2, 8);
			g.fillRect(x + 18, y + 14, 2, 8);
		}

		// Ceinture a outils
		g.setColor(new Color(105, 68, 35));
		g.fillRect(x + 8, y + 21, 14, 2);
		g.setColor(new Color(210, 210, 215));
		g.fillRect(x + 10, y + 22, 2, 4); // tournevis
		g.setColor(new Color(160, 160, 170));
		g.fillRect(x + 19, y + 22, 2, 3); // pince

		// Bras
		g.setColor(tenue);
		g.fillRoundRect(x + 4, y + 15, 4, 8, 3, 3);
		g.fillRoundRect(x + 22, y + 15, 4, 7, 3, 3);

		// Cle a molette
		Stroke ancien = g.getStroke();
		g.setStroke(new BasicStroke(2f));
		g.setColor(cle);
		g.drawLine(x + 25, y + 21, x + 27, y + 9);
		g.setStroke(ancien);
		g.fillOval(x + 24, y + 5, 6, 6);
		g.setColor(new Color(60, 66, 76));
		g.fillRect(x + 26, y + 5, 2, 3); // machoire

		// Gants
		g.setColor(gants);
		g.fillOval(x + 3, y + 21, 5, 5);
		g.fillOval(x + 22, y + 20, 5, 5);

		// Chiffre 2 du rival
		if (chiffre2) {
			Font f = g.getFont();
			g.setFont(new Font("SansSerif", Font.BOLD, 8));
			g.setColor(new Color(255, 210, 60));
			g.drawString("2", x + 13, y + 21);
			g.setFont(f);
		}

		// Visage
		g.setColor(peau);
		g.fillOval(x + 9, y + 6, 12, 11);
		if (barbeBlanche) {
			g.setColor(new Color(245, 245, 245));
			g.fillOval(x + 9, y + 11, 12, 10);
			g.fillRoundRect(x + 10, y + 11, 10, 3, 3, 3);
		} else if (alphaBarbe > 0) {
			g.setColor(new Color(60, 40, 30, alphaBarbe)); // barbe de quelques jours
			g.fillArc(x + 9, y + 6, 12, 11, 180, 180);
		}
		g.setColor(new Color(220, 150, 120));
		g.fillOval(x + 14, y + 11, 3, 3); // nez

		// Yeux / lunettes
		if (lunettesNoires) {
			g.setColor(Color.BLACK);
			g.fillRoundRect(x + 10, y + 9, 10, 3, 2, 2);
			g.setColor(Color.WHITE);
			g.fillRect(x + 11, y + 9, 2, 1);
			g.setColor(new Color(150, 60, 60));
			g.drawLine(x + 19, y + 8, x + 20, y + 13); // cicatrice
			g.setColor(new Color(90, 40, 40));
			g.drawLine(x + 13, y + 15, x + 18, y + 14); // sourire en coin
		} else {
			g.setColor(Color.BLACK);
			g.fillRect(x + 12, y + 10, 2, 2);
			g.fillRect(x + 17, y + 10, 2, 2);
			if (lunettes) {
				g.setColor(new Color(60, 50, 40));
				g.drawOval(x + 10, y + 8, 5, 5);
				g.drawOval(x + 16, y + 8, 5, 5);
				g.drawLine(x + 15, y + 10, x + 16, y + 10);
			} else {
				g.setColor(new Color(130, 60, 50));
				g.drawArc(x + 12, y + 11, 6, 5, 200, 140); // sourire
			}
		}

		// Casque de chantier ou cheveux blancs
		if (casque != null) {
			g.setColor(casque);
			g.fillArc(x + 8, y + 1, 14, 12, 0, 180);
			g.setColor(casque.darker());
			g.fillRect(x + 7, y + 6, 16, 2); // visiere
			g.fillRect(x + 14, y + 1, 2, 5); // arete
			if (type == Type.HEROS) {
				g.setColor(new Color(255, 240, 150, 70));
				g.fillOval(x + 11, y + 2, 8, 6);
				g.setColor(new Color(255, 255, 230));
				g.fillOval(x + 13, y + 3, 4, 3); // lampe frontale
			}
		} else {
			g.setColor(new Color(235, 235, 235));
			g.fillOval(x + 7, y + 8, 4, 7);
			g.fillOval(x + 19, y + 8, 4, 7);
		}
	}
}