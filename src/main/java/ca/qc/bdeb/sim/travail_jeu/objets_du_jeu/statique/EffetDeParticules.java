package ca.qc.bdeb.sim.travail_jeu.objets_du_jeu.statique;

import ca.qc.bdeb.sim.travail_jeu.Camera;
import ca.qc.bdeb.sim.travail_jeu.ObjetDuJeu;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class EffetDeParticules extends ObjetDuJeu {

    // Rayon visuel de la particule
    public static final double RAYON = 10;

    // Charge utilisee dans le calcul du champ electrique
    public static final double CHARGE = 900;

    // Constante simplifiee de Coulomb (pour eviter de très grands nombres)
    public static final double K_COULOMB = 90;

    private final Color couleur;

    /**
     * @param xCentre position X du centre
     * @param yCentre position Y du centre
     * @param couleur couleur à dessiner
     */
    public EffetDeParticules(double xCentre, double yCentre, Color couleur) {
        // On stocke l'objet comme un carre contenant le cercle
        super(xCentre - RAYON, yCentre - RAYON, 2 * RAYON, 2 * RAYON);
        this.couleur = couleur;
    }


    //Les particules sont statiques, elles ne bougent jamais.
    @Override
    public void update(double dt) {
        // Rien à faire : particule immobile
    }


    //Dessine la particule à l'ecran, en tenant compte de la camera.
    @Override
    public void draw(GraphicsContext gc, Camera camera, boolean debugCollision) {
        double ex = camera.mondeVersEcranX(getCentreX() - RAYON);
        double ey = camera.mondeVersEcranY(getCentreY() - RAYON);

        gc.setFill(couleur);
        gc.fillOval(ex, ey, 2 * RAYON, 2 * RAYON);
    }
}