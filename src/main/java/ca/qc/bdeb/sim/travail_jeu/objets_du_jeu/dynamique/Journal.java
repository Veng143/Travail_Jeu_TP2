package ca.qc.bdeb.sim.travail_jeu.objets_du_jeu.dynamique;

import ca.qc.bdeb.sim.travail_jeu.Camera;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class Journal extends ObjetMobileDuJeu {

    // Acceleration verticale vers le bas
    private static final double GRAVITE = 1500;

    // Charge utilisee pour le calcul de la force electrique
    public static final double CHARGE = 900;

    // Masse du journal (influence l'acceleration pour une même force)
    public final double masse;

    // Vitesse maximale pour eviter qu'il parte trop vite
    private static final double VITESSE_MAX = 1500;

    private final Image image;
    private boolean aDetruire = false;

    /**
     * @param x position initiale en X
     * @param y position initiale en Y
     * @param vitesseInitiale vecteur vitesse de depart
     * @param masse masse du journal (peut varier)
     */
    public Journal(double x, double y, Point2D vitesseInitiale, double masse) {
        super(x, y, 52, 31);
        this.velocite = vitesseInitiale;
        this.masse = masse;

        this.image = new Image("journal.png");
    }

    /**
     * @param accelChamp acceleration due au champ electrique
     */
    public void appliquerForces(Point2D accelChamp) {
        // Gravite vers le bas
        Point2D aGravite = new Point2D(0, GRAVITE);

        // Acceleration totale = gravite + champ electrique
        this.acceleration = aGravite.add(accelChamp);
    }


    //Met à jour la position du journal en fonction de l'acceleration et de la vitesse.
    @Override
    public void update(double dt) {
        // Met à jour la vitesse avec l'acceleration
        velocite = velocite.add(acceleration.multiply(dt));

        // Limite la vitesse à une valeur maximale
        double norme = velocite.magnitude();
        if (norme > VITESSE_MAX) {
            velocite = velocite.normalize().multiply(VITESSE_MAX);
        }

        // Met à jour la position avec la vitesse
        x += velocite.getX() * dt;
        y += velocite.getY() * dt;

        // On remet l'acceleration à zero pour la prochaine frame
        acceleration = Point2D.ZERO;
    }


    //Dessine le journal à l'ecran en tenant compte de la camera.
    @Override
    public void draw(GraphicsContext gc, Camera camera, boolean debugCollision) {
        double ex = camera.mondeVersEcranX(x);
        double ey = camera.mondeVersEcranY(y);

        gc.drawImage(image, ex, ey, largeur, hauteur);

        // Affiche le rectangle de collision en mode debug
        if (debugCollision) {
            gc.setStroke(Color.YELLOW);
            gc.strokeRect(ex, ey, largeur, hauteur);
        }
    }

    public boolean isADetruire() {
        return aDetruire;
    }

    public void setADetruire(boolean aDetruire) {
        this.aDetruire = aDetruire;
    }
}