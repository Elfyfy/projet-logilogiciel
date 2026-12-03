package model;

public class CaseLibre extends Case {
    private int nMines;

    public CaseLibre(int x, int y,DemineurGame jeu) {
        super(true,x,y,"case libre",jeu);
        nMines = 0;
    }

    // Getter et Setter :
    public int getNMines() {
        return nMines;
    }
    public void setNMines(int n) {
        nMines = n;
    }
}