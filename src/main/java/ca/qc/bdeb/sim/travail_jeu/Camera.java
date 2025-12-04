package ca.qc.bdeb.sim.travail_jeu;

public class Camera {

    private double x;// position de la camera dans le monde
    private final double largeurEcran; // largeur visible à l'ecran (en pixels)

    /**
     * @param largeurEcran largeur de la fenêtre de jeu
     */
    public Camera(double largeurEcran) {
        this.largeurEcran = largeurEcran;
    }

    public void suivreCamelot(double positionCamelotX) {
        // Position ideale : Camelot à 20% de l'ecran
        x = positionCamelotX - 0.2 * largeurEcran;

        // La camera ne peut pas aller à gauche de 0
        if (x < 0) {
            x = 0;
        }
    }

    public double mondeVersEcranX(double xMonde) {
        return xMonde - x;
    }


    //La camera ne bouge pas verticalement -> conversion identique

    public double mondeVersEcranY(double yMonde) {
        return yMonde;
    }

    public double getX() {
        return x;
    }
}