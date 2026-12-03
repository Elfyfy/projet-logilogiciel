package model;

import java.awt.event.KeyEvent;
import engine.Cmd;

public class Commandes {

    // Actions configurables par le joueur
    public static final Cmd[] ACTIONS = {
        Cmd.Z, Cmd.UP, Cmd.S, Cmd.DOWN,
        Cmd.Q, Cmd.LEFT, Cmd.D, Cmd.RIGHT,
        Cmd.FLAG, Cmd.REVEAL, Cmd.DETECTEUR
    };

    public static final String[] NOMS = {
        "HAUT", "HAUT", "BAS", "BAS",
        "GAUCHE", "GAUCHE", "DROITE", "DROITE",
        "DRAPEAU", "CREUSER", "DETECTER"
    };

    private static final int[] DEFAUT = {
        'z', -KeyEvent.VK_UP,
        's', -KeyEvent.VK_DOWN,
        'q', -KeyEvent.VK_LEFT,
        'd', -KeyEvent.VK_RIGHT,
        'f',
        ' ',
        'e'
    };

    private static final int[] touches = DEFAUT.clone();

    private static int indice(Cmd action) {
        for (int i = 0; i < ACTIONS.length; i++) {
            if (ACTIONS[i] == action) return i;
        }
        return -1;
    }

    public static int identifiant(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_UP || code == KeyEvent.VK_DOWN
                || code == KeyEvent.VK_LEFT || code == KeyEvent.VK_RIGHT) {
            return -code;
        }

        char c = e.getKeyChar();

        if (c != KeyEvent.CHAR_UNDEFINED
                && !java.lang.Character.isISOControl(c)) {
            return java.lang.Character.toLowerCase(c);
        }

        return 0;
    }

    public static int getTouche(Cmd action) {
        int i = indice(action);
        return i < 0 ? 0 : touches[i];
    }

    public static void setTouche(Cmd action, int touche) {
        int i = indice(action);
        if (i < 0) return;

        for (int j = 0; j < touches.length; j++) {
            if (j != i && touches[j] == touche) {
                touches[j] = touches[i];
            }
        }

        touches[i] = touche;
    }

    public static Cmd getAction(int touche) {
        if (touche == 0) return null;

        for (int i = 0; i < touches.length; i++) {
            if (touches[i] == touche) return ACTIONS[i];
        }

        return null;
    }

    public static void reinitialiser() {
        for (int i = 0; i < touches.length; i++) {
            touches[i] = DEFAUT[i];
        }
    }

    public static String nomTouche(int touche) {
        if (touche == -KeyEvent.VK_UP) return "FLÈCHE HAUT";
        if (touche == -KeyEvent.VK_DOWN) return "FLÈCHE BAS";
        if (touche == -KeyEvent.VK_LEFT) return "FLÈCHE GAUCHE";
        if (touche == -KeyEvent.VK_RIGHT) return "FLÈCHE DROITE";
        if (touche == ' ') return "ESPACE";

        return String.valueOf(
            (char) java.lang.Character.toUpperCase(touche)
        );
    }
}