package model;

public class CaseLibre extends Case {
    private int nMines;
    private int nBombes;

    public CaseLibre(int x, int y,DemineurGame jeu) {
        super(true,x,y,"case libre",jeu);
        nMines = 0;
        nBombes = 0;
    }

    // Getter et Setter :
    public int getNMines() {
        return nMines;
    }
    public void setNMines(int n) {
        nMines = n;
    }
    public int getNBombes() {
        return nBombes;
    }

    public void setNBombes(int n) {
        nBombes = n;
    }
}