package model;

public class Case {
    private boolean decouvert;
    private boolean accessible;
    private boolean drapeau;
    private int coordX;
    private int coordY;
    private String sprite;

    private DemineurGame jeu;

    // Constructeurs de la classe
    public Case(boolean acces,int x,int y,String affichage,DemineurGame jeu) {
        decouvert = false;
        accessible = acces;
        drapeau = false;
        coordX = x;
        coordY = y;
        sprite = affichage;

        this.jeu  = jeu;
    }

    // Getter des attributs
    public boolean getDecouvert() {return decouvert;}
    public boolean getAccessible() {return accessible;}
    public boolean getDrapeau() {return drapeau;}
    public int getCoordX() {return coordX;}
    public int getCoordY() {return coordY;}
    public String getSprite() {return sprite;}
    public DemineurGame getJeu() {return this.jeu;}
   
    // Setter des attributs
    public void setDecouvert() {
        decouvert = true; // On ne modifiera l attribut decouvert seulement lorsque le joueur decouvre une case;
    }
    public void setAccessible(boolean acces) {
        accessible = acces;
    }
    public void setDrapeau() {
        drapeau = !drapeau; 
    }
    public void setCoordX(int x) {
        coordX = x;
    }
    public void setCoordY(int y) {
        coordY = y;
    }
    public void setSprite(String affichage) {
        sprite = affichage;
    }
}