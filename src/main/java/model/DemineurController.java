package model;

import java.awt.event.KeyEvent;

import engine.Cmd;
import engine.GameController;

public class DemineurController implements GameController {

	private volatile Cmd commandeEnCours;

	public DemineurController() {
		this.commandeEnCours = Cmd.IDLE;
	}

	@Override
	public Cmd getCommand() {
		Cmd commande = this.commandeEnCours;
		// FLAG, REVEAL, REJOUER, MENU et SUIVANT sont consommées une seule fois
		if (commande == Cmd.FLAG || commande == Cmd.REVEAL
				|| commande == Cmd.REJOUER || commande == Cmd.MENU
				|| commande == Cmd.SUIVANT) {
			this.commandeEnCours = Cmd.IDLE;
		}
		return commande;
	}

	@Override
	public void keyPressed(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
			this.commandeEnCours = Cmd.MENU;
			return;
		}
		if (e.getKeyCode() == KeyEvent.VK_ENTER) {
			this.commandeEnCours = Cmd.SUIVANT;
			return;
		}
		int touche = Commandes.identifiant(e);

		// ZQSD : déplacement du personnage
		switch (e.getKeyCode()) {
			case KeyEvent.VK_Z:
				commandeEnCours = Cmd.Z;
				return;
			case KeyEvent.VK_Q:
				commandeEnCours = Cmd.Q;
				return;
			case KeyEvent.VK_S:
				commandeEnCours = Cmd.S;
				return;
			case KeyEvent.VK_D:
				commandeEnCours = Cmd.D;
				return;
		}

		// Flèches, drapeau et creusage
		Cmd action = Commandes.getAction(touche);
		if (action != null) {
			commandeEnCours = action;
		} else if (e.getKeyCode() == KeyEvent.VK_R) {
			commandeEnCours = Cmd.REJOUER;
		}
	}

	@Override
	public void keyReleased(KeyEvent e) {
		// ne pas écraser une commande pas encore lue par le moteur (boucle de 100 ms)
		if (this.commandeEnCours != Cmd.MENU && this.commandeEnCours != Cmd.REJOUER
				&& this.commandeEnCours != Cmd.SUIVANT) {
			this.commandeEnCours = Cmd.IDLE;
		}
	}

	@Override
	public void keyTyped(KeyEvent e) {
	}

}