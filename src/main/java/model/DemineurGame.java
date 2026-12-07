package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

import engine.Cmd;
import engine.Game;
import engine.SoundManager;

public class DemineurGame implements Game {

	private int niveau;
	private static final int[] CASES_PAR_ZONE = {7, 15, 30};
	private static final int[] RAYON_ZONE     = {2, 3, 4};
	private int lignes;
	private int colonnes;
	private Case[][] grille;
	private int curseurLigne = 0;
	private int curseurColonne = 0;
	private int joueurLigne;
	private int joueurColonne;
	private int nbMines;
	private static final int NB_ECROUS = 10;
	private static final double RATIO_BOMBES = 0.40;
	private static final int MAX_ESSAIS = 2000;
	private boolean[][] ecrous;
	private int nbEcrousRecuperes = 0;
	private Chronometre chronometre; 
	private CaseBombe[] bombes;
	private boolean isOver;
	private Character hero;
	private boolean detecteurActif = false;
	private boolean[][] minesDetectees;
	private static final int DELAI = 2;

	// AJOUT : infos pour l'explosion
	private long tempsDefaite;
	private int ligneExplosion, colonneExplosion;

	// AJOUT : victoire
	private boolean isWon;
	private long tempsVictoire;
	private boolean retourMenu; // AJOUT : Échap -> retour au menu
	private boolean niveauSuivant;
	private boolean niveauSuivantPossible;
	private boolean niveauSeul;
	private static boolean moderateur = false;
	private boolean bombesModoActivees = false;
	public static void basculerModerateur() {
		moderateur = !moderateur;
	}
	private void toutDecouvrirSaufMines() {
		for (int l = 0; l < lignes; l++) {
			for (int c = 0; c < colonnes; c++) {
				if (!(grille[l][c] instanceof CaseMinee) && !grille[l][c].getDecouvert()) {
					grille[l][c].setDecouvert();
				}
			}
		}
		if (!bombesModoActivees) {
			bombesModoActivees = true;
			for (CaseBombe bombe : bombes) {
				if (!bombe.getBlown()) {
					bombe.setActive(true);
				}
			}
		}
	}
	
	private void initialiserDepart() {
		grille[joueurLigne][joueurColonne].setDecouvert();
		if (isDefined(joueurLigne, joueurColonne + 1)) {
			grille[joueurLigne][joueurColonne + 1].setDecouvert();
		}
		if (isDefined(joueurLigne + 1, joueurColonne)) {
			grille[joueurLigne + 1][joueurColonne].setDecouvert();
		}
	}
	private boolean estAdjacenteAuJoueur(int ligne, int colonne) {
		int dl = Math.abs(ligne - joueurLigne);
		int dc = Math.abs(colonne - joueurColonne);
		return dl <= 1 && dc <= 1 && (dl + dc > 0);
	}
	private void deplacerJoueur(int dl, int dc) {
		int nouvelleLigne = joueurLigne + dl;
		int nouvelleColonne = joueurColonne + dc;
		if (!isDefined(nouvelleLigne, nouvelleColonne)) {
			return;
		}
		Case cible = grille[nouvelleLigne][nouvelleColonne];
		if (!cible.getDecouvert() || cible.getDrapeau()) {
			return;
		}
		joueurLigne = nouvelleLigne;
		joueurColonne = nouvelleColonne;
		hero.setRow(joueurLigne);
		hero.setColumn(joueurColonne);
		curseurLigne = joueurLigne;
    	curseurColonne = joueurColonne;
		ramasserEcrou(joueurLigne, joueurColonne);

		if (!isOver) {
			verifierVictoire();
		}
	}
	public DemineurGame(int lignes, int colonnes, int nbMines) {
		this(lignes, colonnes, nbMines, 0);
	}

	public DemineurGame(int lignes, int colonnes, int nbMines, int niveau) {
		this.lignes = lignes;
		this.colonnes = colonnes;
		this.nbMines = nbMines;
		this.niveau = Math.max(0, Math.min(2, niveau));
		initialiser();
	}
	
	private void placerBombes() {
		ArrayList<int[]> positions = new ArrayList<>();
		for (int l = 0; l < lignes; l++) {
			for (int c = 0; c < colonnes; c++) {
				if (grille[l][c] instanceof CaseLibre && !grille[l][c].getDecouvert()) {
					positions.add(new int[]{l, c});
				}
			}
		}
		Collections.shuffle(positions);
		int nombreVoulu = Math.max(1, (int) Math.round(nbMines * RATIO_BOMBES));
		int nombre = Math.min(nombreVoulu, positions.size());
		bombes = new CaseBombe[nombre];
		int[][] zoneCroix = creerZoneAleatoire();
		for (int i = 0; i < nombre; i++) {
			int l = positions.get(i)[0];
			int c = positions.get(i)[1];
			CaseBombe bombe = new CaseBombe(
				l, c, DELAI, zoneCroix, this
			);
			grille[l][c] = bombe;
			bombes[i] = bombe;
		}
	}

	private void placerEcrous() {
		ArrayList<int[]> positions = new ArrayList<>();
		for (int l = 0; l < lignes; l++) {
			for (int c = 0; c < colonnes; c++) {
				if (grille[l][c] instanceof CaseLibre
						&& ((CaseLibre) grille[l][c]).getNMines() == 0
						&& (l != joueurLigne || c != joueurColonne)) {
					positions.add(new int[]{l, c});
				}
			}
		}
		Collections.shuffle(positions);
		int nombre = Math.min(NB_ECROUS, positions.size());
		for (int i = 0; i < nombre; i++) {
			int l = positions.get(i)[0];
			int c = positions.get(i)[1];
			ecrous[l][c] = true;
		}
	}

	private void ramasserEcrou(int l, int c) {
		if (ecrous[l][c]) {
			ecrous[l][c] = false;
			nbEcrousRecuperes++;
		}
	}

	private void activerDetecteur() {
		if (nbEcrousRecuperes < 2) {
			return;
		}
		nbEcrousRecuperes -=2;
		detecteurActif = true;
		minesDetectees = new boolean[lignes][colonnes];
		for (int l = 0; l < lignes; l++) {
			for (int c = 0; c < colonnes; c++) {
				if (dansPorteeDetecteur(l, c) && grille[l][c] instanceof CaseMinee) {
					minesDetectees[l][c] = true;
				}
			}
		}
	}

	private boolean dansPorteeDetecteur(int l, int c) {
		return Math.abs(l - joueurLigne) <= 2 && Math.abs(c - joueurColonne) <= 2;
	}

	// AJOUT : (ré)initialise la partie, utilisée au démarrage et pour rejouer
	private void initialiser() {
		this.grille = new Case[lignes][colonnes];
		this.curseurLigne = 0;
		this.curseurColonne = 0;
		this.joueurLigne = 0;
		this.joueurColonne = 0;
		this.chronometre = new Chronometre();
		this.bombes = new CaseBombe[0];
		this.isOver = false;
		this.isWon = false;      
		this.retourMenu = false;  
		Sprite[] sprites = new Sprite[1];
		this.hero = new Character(joueurLigne, joueurColonne, sprites);
		this.niveauSuivant = false;
		this.ecrous = new boolean[lignes][colonnes];
		this.nbEcrousRecuperes = 0;
		this.bombesModoActivees = false;

		placerMines(nbMines, joueurLigne, joueurColonne);//pt de départ du joueur.euse
		creerCasesLibres();
		initialiserDepart();
		placerBombes();
		calculerVoisines();
		placerEcrous();
	}

	// AJOUT
	public void rejouer() {
		initialiser();
	}

	private int abs(int z){if(z<0){return abs(-z);};return z;}
	// valeur absolue (on peut utiliser Math.abs())

	private boolean isDefined(int l,int c){return(l>-1)&&(c>-1)&&(l<lignes)&&(c<colonnes);}
	// vérifie que la case l,c est valide dans la grille de jeu

	private int KAround(int k,int l,int c,int[][][] verif){
		int count=0;
		for(int i=l-1;i<l+2;i++){for(int j=c-1;j<c+2;j++) {
				if((100*i+j!=100*l+c)&&isDefined(i,j)&&(verif[i][j][0]==k)){count++;}}}
		return count;} //nb d'élément(s) k autour de la case (l,c)

	private int UnkAround(int l,int c,int[][][] verif){return KAround(0,l,c,verif);}
	private int PndAround(int l,int c,int[][][] verif){return KAround(1,l,c,verif);}

	private void placerMines(int nbMines,int lDep,int cDep) {
		boolean keep=true;Random alea=new Random();
		int posees;int[][][] verif;
		int essais=0;
		nbMines=Math.min(nbMines,lignes*colonnes-4);
		this.nbMines=nbMines;
		while(keep){
			essais++;
			posees=0;verif=new int[lignes][colonnes][4];boolean change=true;
			verif[lDep][cDep][0]=2;
			while(posees<nbMines){
				int l=alea.nextInt(lignes);int c=alea.nextInt(colonnes);
				if((abs(l-lDep)<2)&&(abs(c-cDep)<2)) continue;
				if(verif[l][c][3]==0){
					verif[l][c][3]=1;//présence d'une mine
					posees++;
					for(int i=l-1;i<l+2;i++){for(int j=c-1;j<c+2;j++){
						if((100*i+j!=100*l+c)&&isDefined(i,j)){verif[i][j][2]++;}}} } }
			while(change){
				change=false;
				for(int l=0;l<lignes;l++){for(int c=0;c<colonnes;c++){
					if(verif[l][c][0]==2){
						if(PndAround(l,c,verif)==verif[l][c][2]){
							for(int i=l-1;i<l+2;i++){for(int j=c-1;j<c+2;j++){
								if(isDefined(i,j)&&(verif[i][j][0]==0)){
									verif[i][j][0]=2;change=true;}}} }
						else if(UnkAround(l,c,verif)==verif[l][c][2]){
							for(int i=l-1;i<l+2;i++){for(int j=c-1;j<c+2;j++){
								if(isDefined(i,j)&&(verif[i][j][0]==0)){
									verif[i][j][0]=1;change=true;}}} } }} } }
			keep=false;
			for(int l=0;l<lignes;l++){for(int c=0;c<colonnes;c++){if(verif[l][c][0]==0){keep=true;}}}
			if(keep && essais>=MAX_ESSAIS) keep=false; // AJOUT : on abandonne et on garde cette grille
			if(keep==false){
				for(int l=0;l<lignes;l++){for(int c=0;c<colonnes;c++){
					if(verif[l][c][3]==1){grille[l][c]=new CaseMinee(c,l,this);}}} } } }

	// Toutes les cases encore vides deviennent des CaseLibre
	private void creerCasesLibres() {
		for (int l = 0; l < lignes; l++) {
			for (int c = 0; c < colonnes; c++) {
				if (grille[l][c] == null) {
					grille[l][c] = new CaseLibre(c,l,this);
				}
			}
		}
	}

	private int[][] creerZoneAleatoire() {
		int rayon = RAYON_ZONE[niveau];
		ArrayList<int[]> positions = new ArrayList<>();
		for (int dl = -rayon; dl <= rayon; dl++) {
			for (int dc = -rayon; dc <= rayon; dc++) {
				if (dl * dl + dc * dc <= rayon * rayon) {
					positions.add(new int[]{dl, dc});
				}
			}
		}
		Collections.shuffle(positions);
		int nombre = Math.min(CASES_PAR_ZONE[niveau], positions.size());
		int[][] zone = new int[nombre][2];
		for (int i = 0; i < nombre; i++) {
			zone[i] = positions.get(i);
		}
		return zone;
	}

	private void calculerVoisines() {
		for (int l = 0; l < lignes; l++) {
			for (int c = 0; c < colonnes; c++) {
				if (!(grille[l][c] instanceof CaseLibre)) continue;

				int mines = 0;
            	int bombes = 0;
				for (int dl = -1; dl <= 1; dl++) {
					for (int dc = -1; dc <= 1; dc++) {
						if (dl == 0 && dc == 0) continue;
						int nl = l + dl;
						int nc = c + dc;
						if (isDefined(nl,nc) && grille[nl][nc] instanceof CaseMinee) {
							mines++;
						}
						if (isDefined(nl,nc) && grille[nl][nc] instanceof CaseBombe) {
							bombes++;
						}
					}
				}
				CaseLibre caseLibre = (CaseLibre) grille[l][c];
				caseLibre.setNMines(mines);
				caseLibre.setNBombes(bombes);
			}
		}
	}

	private void decouvrir(int l, int c) {
		if (!isDefined(l, c)) return;
		Case cible = grille[l][c];
		if (cible.getDecouvert() || cible.getDrapeau()) return;
		if (cible instanceof CaseMinee) {
			declencherDefaite(l, c);
			return;
		}
		if (cible instanceof CaseBombe) {
			((CaseBombe) cible).setActive(true);
		}
		chronometre.demarrer();
		cible.setDecouvert();
		if (cible instanceof CaseLibre && ((CaseLibre) cible).getNMines() == 0 && ((CaseLibre) cible).getNBombes() == 0) {
			for (int dl = -1; dl <= 1; dl++) {
				for (int dc = -1; dc <= 1; dc++) {
					if (dl == 0 && dc == 0) continue;
					decouvrir(l + dl, c + dc);
				}
			}
		}
	}

	// AJOUT : défaite = on mémorise où et quand, puis on révèle toutes les mines
	public void declencherDefaite(int l, int c) {
		isOver = true;
		SoundManager.playSound("explosion.wav");
		chronometre.arreter();
		tempsDefaite = System.currentTimeMillis();
		ligneExplosion = l;
		colonneExplosion = c;
		for (int i = 0; i < lignes; i++) {
			for (int j = 0; j < colonnes; j++) {
				if (grille[i][j] instanceof CaseMinee) grille[i][j].setDecouvert();
			}
		}
	}

	// AJOUT : victoire si toutes les cases non minées sont découvertes
	private void verifierVictoire() {
		if (isOver || isWon) {
			return;
		}

		for (int l = 0; l < lignes; l++) {
			for (int c = 0; c < colonnes; c++) {
				if (!(grille[l][c] instanceof CaseMinee) && !grille[l][c].getDecouvert()) {
					return; // il reste une case sûre à découvrir
				}
			}
		}

		for (CaseBombe bombe : bombes) {
			if (!bombe.getBlown()) {
				return;
			}
		}
		
		isWon = true;
		chronometre.arreter();
		tempsVictoire = System.currentTimeMillis();
		// chronometre.arreter(); // à décommenter si Chronometre possède une méthode d'arrêt
	}

	private int NbDrapeaux() {
		int compteur = 0;
		for (int l = 0; l < lignes; l++) {
			for (int c = 0; c < colonnes; c++) {
				if (grille[l][c].getDrapeau()) {
					compteur++;
				}
			}
		}
		return compteur;
	}

	// Getters
	public int getLignes() { return lignes; }
	public int getColonnes() { return colonnes; }
	public Case getCase(int l, int c) { return grille[l][c]; }
	public int getCurseurLigne() { return curseurLigne; }
	public int getCurseurColonne() { return curseurColonne; }
	public Chronometre getChronometre() { return chronometre; }
	public int getNbMines() { return nbMines; }
	public int getMinesRestantes() { return nbMines - getNbDrapeaux(); }
	public int getNbDrapeaux() { return NbDrapeaux(); }
	public CaseBombe[] getBomb() {return this.bombes;}
	public int getNbBombes() {return this.bombes.length;}
	public boolean getIsOver() {return this.isOver;}
	public Character getHero() {return this.hero;}
	public int getJoueurLigne() {return joueurLigne;}
	public int getJoueurColonne() {return joueurColonne;}
	public long getTempsDefaite() { return tempsDefaite; }
	public int getLigneExplosion() { return ligneExplosion; }
	public int getColonneExplosion() { return colonneExplosion; }
	public boolean getIsWon() { return isWon; }
	public long getTempsVictoire() { return tempsVictoire; }
	public boolean getRetourMenu() { return retourMenu; }
	public boolean getNiveauSuivant() { return niveauSuivant; }
	public boolean getNiveauSuivantPossible() { return niveauSuivantPossible; }
	public boolean aEcrou(int l, int c) {return ecrous[l][c];}
	public int getNbEcrousRecuperes() {return nbEcrousRecuperes;}
	public void setNiveauSuivantPossible(boolean b) { this.niveauSuivantPossible = b; }
	public boolean getNiveauSeul() { return niveauSeul; }
	public boolean getDetecteurActif() {return detecteurActif;}
	public boolean estMineDetectee(int l, int c) {return detecteurActif && minesDetectees != null && minesDetectees[l][c];}
	public void setNiveauSeul(boolean b) { this.niveauSeul = b; }
	public void setIsOver() {this.isOver = true;}
	public int getNombreBombesRestantes() {
		int res = 0;
		for (CaseBombe bombe : bombes) {
			if (!bombe.getBlown()) {res++;}
		} return res;
	}
	
	@Override
	public void evolve(Cmd cmd) {
		// MODIF : Échap marche à tout moment (partie en cours, défaite ou victoire)
		if (cmd == Cmd.MENU) {
			retourMenu = true;
			return;
		}

		// Actualisation des bombes en temps réel
		if (!isOver && !isWon) {
			for (CaseBombe bombe : bombes) {
				bombe.actualiser();
			}

			if (!isOver) {
				verifierVictoire();
			}
		}

		if (isOver || isWon) {
		if (cmd == Cmd.REJOUER) rejouer();
		else if (cmd == Cmd.SUIVANT && isWon) {
			if (niveauSeul) retourMenu = true;
			else if (niveauSuivantPossible) niveauSuivant = true;
		}
		return;
}

		switch (cmd) {
			case UP:    if (curseurLigne > Math.max(0,joueurLigne-1)) curseurLigne--; break;
			case DOWN:  if (curseurLigne < Math.min(lignes-1,joueurLigne+1)) curseurLigne++; break;
			case LEFT:  if (curseurColonne > Math.max(0,joueurColonne-1)) curseurColonne--; break;
			case RIGHT: if (curseurColonne < Math.min(colonnes-1,joueurColonne+1)) curseurColonne++; break;
			case Z: deplacerJoueur(-1, 0); break;
			case S: deplacerJoueur(1, 0); break;
			case Q: deplacerJoueur(0, -1); break;
			case D: deplacerJoueur(0, 1); break;
			case FLAG:
				Case cible = grille[curseurLigne][curseurColonne];
				if (!cible.getDecouvert()) cible.setDrapeau();
				break;
			case REVEAL:
				if (estAdjacenteAuJoueur(curseurLigne, curseurColonne)) {
					Case cible2 = grille[curseurLigne][curseurColonne];
					if (!cible2.getDecouvert() && !cible2.getDrapeau()) {
						decouvrir(curseurLigne, curseurColonne);
					}
				}
				if (moderateur && !isOver) toutDecouvrirSaufMines();
				if (!isOver) verifierVictoire();
				break;
			case DETECTEUR:
				activerDetecteur();
				break;
			default:
				break; // IDLE, REJOUER, MENU, SUIVANT, MODO : rien à faire pendant la partie
			}
	}

	@Override
	public boolean isFinished() {
		return retourMenu || niveauSuivant;
	}
}