package model;

public class CaseBombe extends Case {

    private int delai;
    private int[][] zone;
    private boolean active; 
    private boolean blown;
    private long debutCompte;
    private long dureeCompte;

    public CaseBombe(int l, int c, int delai, int[][] zone,DemineurGame jeu) {
        super(false,l,c,"bombe",jeu);
        this.delai = delai;
        this.zone = zone;
        this.active = false;
        this.blown = false;
        this.dureeCompte = delai * 1000L;
        this.debutCompte = 0;
    }
    
    // Methodes
    public void countDown() {
        if (this.active) {
            if (this.delai == 0) {
                this.explose();
            } else {
                this.delai--;
            }
        }
    }

    public void explose() {
        int x=this.getCoordX(), y=this.getCoordY();
        int xh=this.getJeu().getJoueurLigne(), yh=this.getJeu().getJoueurColonne();
        for (int k = 0; k < this.zone.length; k++) {
            int dx=this.zone[k][0], dy=this.zone[k][1];
            if ((xh == x+dx) && (yh == y+dy)) {
                this.getJeu().declencherDefaite(xh,yh);
            }
        }
        this.setActive(false);
        this.setBlown(true);
    }

    public void actualiser() {
        if (active && !blown) {
            long tempsEcoule = System.currentTimeMillis() - debutCompte;
            if (tempsEcoule >= dureeCompte) {
                explose();
            }
        }
    }

    // Getter et setter
    public int getDelai() {
        if (!active || blown) {
            return delai;
        }
        long tempsRestant = dureeCompte - (System.currentTimeMillis() - debutCompte);
        return Math.max(0, (int) Math.ceil(tempsRestant / 1000.0));
    }
    public void setDelai(int dt) {this.delai = dt;}
    public int[][] getZone() {return this.zone;}
    public void setZone(int[][] zone) {this.zone = zone;}
    public boolean getActive() {return this.active;}
    public void setActive(boolean b) {
        if (active && !this.active && !blown) {
            debutCompte = System.currentTimeMillis();
        } 
        this.active = b;
    }
    public boolean getBlown() {return this.blown;}
    public void setBlown(boolean b) {this.blown = b;}
    
}
