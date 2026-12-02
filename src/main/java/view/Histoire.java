package view;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;

/**
 * Histoire minimaliste : une image + son texte, on avance avec ESPACE / ENTREE, ECHAP pour passer.
 *
 *   Histoire.avantNiveau(0)  -> debut de l'histoire (avant le niveau 1)
 *   Histoire.avantNiveau(8)  -> avant le dernier niveau
 *   Histoire.fin()           -> retrouvailles (apres le dernier niveau)
 *   (les autres numeros ne font rien)
 */
public class Histoire extends JDialog {

	private static final String HEROS = "Léo";
	private static final String GRAND_PERE = "Papy Gaspard";
	private static final String PERE = "Marc";

	// {image, texte}  -- les images sont dans le dossier "images", a cote de menu_fond.png
	private static String[][] scenario(int id) {
		switch (id) {
		case 0:
			return new String[][] {
				{"image1 logiciel.png", "Il y a longtemps, " + GRAND_PERE + " était le meilleur plombier du monde."},
				{"image2 logiciel.png", "Jaloux, Numéro 2, le deuxième meilleur plombier, l'a enlevé une nuit."},
				{"image3 logiciel.png", PERE + ", son fils, est parti à sa recherche."},
				{"image4 logiciel.png", "Mais il a échoué dans un chantier piégé et n'est jamais revenu."},
				{"image5 logiciel.png", HEROS + " fait un serment : devenir le meilleur plombier du monde et retrouver son grand-père."},
				{"image6 logiciel.png", "Neuf chantiers l'attendent. Voici le premier."},
			};
		case 8:
			return new String[][] {
				{"image7 logiciel.png", "Le neuvième et dernier chantier."},
				{"image8 logiciel.png", "Face à Numéro 2, " + HEROS + " doit sauver " + GRAND_PERE + "."},
			};
		case 9:
			return new String[][] {
				{"image9 logiciel.png", "Le dernier tuyau est réparé. " + HEROS + " retrouve son grand-père. Il est devenu le meilleur plombier du monde."},
			};
		default:
			return null;
		}
	}

	public static void avantNiveau(int numero) {
		jouer(scenario(numero));
	}

	public static void fin() {
		jouer(scenario(9));
	}

	private static void jouer(String[][] diapos) {
		if (diapos != null) new Histoire(diapos).setVisible(true);
	}

	// ------------------------------------------------------------------

	private final String[][] diapos;
	private final BufferedImage[] images;
	private int index = 0;

	private Histoire(String[][] diapos) {
		super((Frame) null, "Démineur - Histoire", true);
		this.diapos = diapos;
		images = new BufferedImage[diapos.length];
		for (int i = 0; i < diapos.length; i++) {
			try {
				images[i] = ImageIO.read(Histoire.class.getResource("/images/" + diapos[i][0]));
			} catch (Exception e) {
				System.err.println("[Histoire] image introuvable : " + diapos[i][0]);
			}
		}

		JPanel panneau = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				dessiner((Graphics2D) g, getWidth(), getHeight());
			}
		};
		panneau.setFocusable(true);
		panneau.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				int k = e.getKeyCode();
				if (k == KeyEvent.VK_ESCAPE) {
					dispose();
				} else if (k == KeyEvent.VK_SPACE) {
					if (++index >= Histoire.this.diapos.length) dispose();
				}
				panneau.repaint();
			}
		});
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowOpened(WindowEvent e) {
				panneau.requestFocusInWindow();
			}
		});

		setContentPane(panneau);
		if (MenuPrincipal.isPleinEcran()) {
			setUndecorated(true);
			setBounds(new Rectangle(Toolkit.getDefaultToolkit().getScreenSize()));
		} else {
			Rectangle utile = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
			panneau.setPreferredSize(new Dimension(Math.min(1000, utile.width - 40), Math.min(700, utile.height - 60)));
			setResizable(true);
			setDefaultCloseOperation(DISPOSE_ON_CLOSE);
			pack();
			setLocationRelativeTo(null);
		}
	}

	private void dessiner(Graphics2D g, int w, int h) {
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g.setColor(Color.BLACK);
		g.fillRect(0, 0, w, h);

		// image : agrandie ou reduite pour tenir dans la fenetre (place pour le texte en bas)
		int hauteurTexte = h / 5;
		BufferedImage im = images[index];
		if (im != null) {
			double echelle = Math.min((w - 40.0) / im.getWidth(), (h - hauteurTexte - 20.0) / im.getHeight());
			int iw = (int) (im.getWidth() * echelle);
			int ih = (int) (im.getHeight() * echelle);
			g.drawImage(im, (w - iw) / 2, 10, iw, ih, null);
		}

		// texte, affiche d'un coup, centre
		int taille = Math.max(14, h / 30);
		g.setFont(new Font("SansSerif", Font.PLAIN, taille));
		g.setColor(Color.WHITE);
		FontMetrics fm = g.getFontMetrics();
		List<String> lignes = decouper(diapos[index][1], fm, w - 80);
		int y = h - hauteurTexte + taille * 2;
		for (String ligne : lignes) {
			g.drawString(ligne, (w - fm.stringWidth(ligne)) / 2, y);
			y += (int) (taille * 1.4);
		}

		g.setFont(new Font("SansSerif", Font.PLAIN, Math.max(10, h / 60)));
		g.setColor(Color.GRAY);
		String aide = "ESPACE : suite      ECHAP : passer";
		g.drawString(aide, (w - g.getFontMetrics().stringWidth(aide)) / 2, h - 8);
	}

	private static List<String> decouper(String texte, FontMetrics fm, int largeurMax) {
		List<String> lignes = new ArrayList<>();
		String cur = "";
		for (String mot : texte.split(" ")) {
			String essai = cur.isEmpty() ? mot : cur + " " + mot;
			if (fm.stringWidth(essai) > largeurMax && !cur.isEmpty()) {
				lignes.add(cur);
				cur = mot;
			} else {
				cur = essai;
			}
		}
		if (!cur.isEmpty()) lignes.add(cur);
		return lignes;
	}
}