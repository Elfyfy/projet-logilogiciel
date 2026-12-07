package start;
import engine.GameEngineGraphical;
import engine.SoundManager;
import model.DemineurGame;
import model.DemineurPainter;
import model.DemineurController;
import model.Theme;
import view.Histoire;
import view.MenuPrincipal;

public class Main {
	public static void main(String[] args) throws InterruptedException {
		boolean retourChoixNiveau = false;                
		MenuPrincipal.Parametres choix;
		SoundManager.playMusic("menu.wav");
		while ((choix = MenuPrincipal.afficher(retourChoixNiveau)) != null) {
			if (choix.histoire) {
				jouerHistoire();
				retourChoixNiveau = false;
			} else {
				jouerNiveauSeul(choix.niveau, choix.taille);
				retourChoixNiveau = true;}
			SoundManager.playMusic("menu.wav");}
		System.exit(0);}
	private static void jouerNiveauSeul(int niveau, int taille) throws InterruptedException {
		int[] dim = MenuPrincipal.dimensionsPourTaille(taille);
		int nbMines = MenuPrincipal.calculerNbMines(dim[0], dim[1], niveau);

		// MODIF : on transmet la difficulté (0 = facile, 1 = moyen, 2 = difficile)
		DemineurGame game = new DemineurGame(dim[0], dim[1], nbMines, niveau);
		game.setNiveauSeul(true);
		DemineurPainter painter = new DemineurPainter(game, Theme.pour(niveau));
		SoundManager.playMusic("jeu.wav");
		new GameEngineGraphical(game, painter, new DemineurController(), MenuPrincipal.isPleinEcran()).run();
	}
	private static void jouerHistoire() throws InterruptedException {
		int niveau = 0;
		int taille = 0;
		boolean enchainer = true;
		while (enchainer) {
			int numero = niveau * 3 + taille;
			boolean dernier = (numero == 8);
			SoundManager.playMusic("jeu.wav");
			Histoire.avantNiveau(numero);

			int[] dim = MenuPrincipal.dimensionsPourTaille(taille);
			int nbMines = MenuPrincipal.calculerNbMines(dim[0], dim[1], niveau);

			// MODIF : on transmet la difficulté (0 = facile, 1 = moyen, 2 = difficile)
			DemineurGame game = new DemineurGame(dim[0], dim[1], nbMines, niveau);
			game.setNiveauSuivantPossible(true);
			DemineurPainter painter = new DemineurPainter(game, Theme.pour(niveau));
			painter.setDernierNiveau(dernier);
			new GameEngineGraphical(game, painter, new DemineurController(), MenuPrincipal.isPleinEcran()).run();

			if (game.getNiveauSuivant()) {
				if (dernier) {
					Histoire.fin();
					enchainer = false;
				} else {
					taille++;
					if (taille > 2) {taille = 0; niveau++;}
				}
			} else {
				enchainer = false;
			}
		}
	}
}