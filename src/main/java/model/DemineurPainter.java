
package model;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import engine.GamePainter;

public class DemineurPainter implements GamePainter {

    private static final int TAILLE_CASE = 30;
    private static final int HAUTEUR_HEADER = 35;

    private final DemineurGame jeu;

    // Sprites conservés pour la compatibilité avec les autres classes.
    public static final Sprite spriteMine =
            new Sprite("/images/mine.png", TAILLE_CASE - 6);

    public static final Sprite spriteGilet =
            new Sprite("/images/gilet.png", TAILLE_CASE - 4);

    public static final Sprite spriteFlag =
            new Sprite("/images/flag.png", TAILLE_CASE - 6);

    public DemineurPainter(DemineurGame jeu) {
        this.jeu = jeu;
    }

    public DemineurPainter(DemineurGame jeu, Theme theme) {
        this.jeu = jeu;
    }

    @Override
    public void draw(BufferedImage im) {

        Graphics2D g = im.createGraphics();

        int largeur = getWidth();
        int hauteur = getHeight();

        // Fond
        g.setColor(Color.DARK_GRAY);
        g.fillRect(0, 0, largeur, hauteur);

        // En-tête
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, largeur, HAUTEUR_HEADER);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 13));

        g.drawString(
            "Temps : " + jeu.getChronometre().getTempsFormate(),
            10, 23
        );

        String drapeaux = "Plots : " + jeu.getNbDrapeaux()
                + "/" + jeu.getNbMines();

        int largeurTexte = g.getFontMetrics().stringWidth(drapeaux);

        g.drawString(drapeaux, largeur - largeurTexte - 10, 23);

        // Grille
        for (int l = 0; l < jeu.getLignes(); l++) {
            for (int c = 0; c < jeu.getColonnes(); c++) {

                int x = c * TAILLE_CASE;
                int y = HAUTEUR_HEADER + l * TAILLE_CASE;

                Case cellule = jeu.getCase(l, c);

                // Couleur de la case
                if (cellule.getDecouvert()) {

                    g.setColor(Color.LIGHT_GRAY);

                } else {

                    g.setColor(new Color(110, 110, 110));

                }

                g.fillRect(x, y, TAILLE_CASE, TAILLE_CASE);

                // Contenu de la case
                if (cellule.getDecouvert()) {

                    if (cellule instanceof CaseMinee) {

                        g.setColor(Color.RED);
                        g.setFont(new Font("Arial", Font.BOLD, 18));
                        g.drawString("*", x + 11, y + 22);

                    } else if (cellule instanceof CaseLibre) {

                        int n = ((CaseLibre) cellule).getNMines();

                        if (n > 0) {
                            g.setColor(Color.BLUE);
                            g.setFont(new Font("Arial", Font.BOLD, 16));
                            g.drawString(
                                String.valueOf(n),
                                x + 11, y + 21
                            );
                        }
                    }

                } else if (cellule.getDrapeau()) {

                    g.setColor(Color.RED);
                    g.setFont(new Font("Arial", Font.BOLD, 18));
                    g.drawString("F", x + 10, y + 22);

                }

                // Bordure
                g.setColor(Color.BLACK);
                g.drawRect(x, y, TAILLE_CASE, TAILLE_CASE);
            }
        }

        // Joueur : carré bleu
        int joueurX = jeu.getJoueurColonne() * TAILLE_CASE;
        int joueurY = HAUTEUR_HEADER
                + jeu.getJoueurLigne() * TAILLE_CASE;

        g.setColor(Color.BLUE);
        g.fillRect(joueurX + 5, joueurY + 5, 20, 20);

        // Curseur : bordure jaune indépendante
        int curseurX = jeu.getCurseurColonne() * TAILLE_CASE;
        int curseurY = HAUTEUR_HEADER
                + jeu.getCurseurLigne() * TAILLE_CASE;

        g.setColor(Color.YELLOW);
        g.drawRect(
            curseurX + 1,
            curseurY + 1,
            TAILLE_CASE - 3,
            TAILLE_CASE - 3
        );

        // Écran de fin
        if (jeu.getIsOver() || jeu.getIsWon()) {

            g.setColor(Color.BLACK);
            g.fillRect(0, 0, largeur, hauteur);

            g.setFont(new Font("Arial", Font.BOLD, 25));

            if (jeu.getIsWon()) {
                g.setColor(Color.GREEN);
                afficherCentre(g, "VICTOIRE !");
            } else {
                g.setColor(Color.RED);
                afficherCentre(g, "DEFAITE !");
            }

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.PLAIN, 15));

            g.drawString("R : Rejouer",
                    largeur / 2 - 40, hauteur / 2 + 35);

            g.drawString("Echap : Menu",
                    largeur / 2 - 45, hauteur / 2 + 60);
        }

        g.dispose();
    }

    private void afficherCentre(Graphics2D g, String texte) {

        int largeurTexte = g.getFontMetrics().stringWidth(texte);

        g.drawString(
            texte,
            (getWidth() - largeurTexte) / 2,
            getHeight() / 2
        );
    }

    @Override
    public void dessinerFond(Graphics2D g, int largeurEcran,
            int hauteurEcran, int xJeu, int largeurJeu) {

        g.setColor(Color.DARK_GRAY);
        g.fillRect(0, 0, largeurEcran, hauteurEcran);
    }

    @Override
    public int getWidth() {
        return jeu.getColonnes() * TAILLE_CASE;
    }

    @Override
    public int getHeight() {
        return jeu.getLignes() * TAILLE_CASE + HAUTEUR_HEADER;
    }
}
