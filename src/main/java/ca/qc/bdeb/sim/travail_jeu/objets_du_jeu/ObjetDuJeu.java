package ca.qc.bdeb.sim.travail_jeu;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;

public abstract class ObjetDuJeu {

    // Position en haut-gauche de l'objet
    protected double x;
    protected double y;

    // Dimensions de l'objet (pixels)
    protected double largeur;
    protected double hauteur;

    public ObjetDuJeu(double x, double y, double largeur, double hauteur) {
        this.x = x;
        this.y = y;
        this.largeur = largeur;
        this.hauteur = hauteur;
    }

    public abstract void update(double dt);

    public abstract void draw(GraphicsContext gc, Camera camera, boolean debugCollision);

    public Rectangle2D getRectangleCollision() {
        return new Rectangle2D(x, y, largeur, hauteur);
    }

    public double getCentreX() {
        return x + largeur / 2.0;
    }

    public double getCentreY() {
        return y + hauteur / 2.0;
    }

    //Getters
    public double getX() { return x; }

    public double getY() { return y; }

    public double getLargeur() { return largeur; }

    public double getHauteur() { return hauteur; } // pas utiliser, delete later
}