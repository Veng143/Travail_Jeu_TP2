package ca.qc.bdeb.sim.travail_jeu.objets_du_jeu.dynamique;

import ca.qc.bdeb.sim.travail_jeu.Camera;
import ca.qc.bdeb.sim.travail_jeu.Input;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

public class Camelot extends ObjetMobileDuJeu {

    // Vitesses horizontales minimales, maximales et cible
    private static final double VITESSE_MIN = 200;
    private static final double VITESSE_MAX = 600;
    private static final double VITESSE_CIBLE = 400;

    // Acceleration due aux contrôles et à la gravite
    private static final double ACCEL_CONTROLES = 300;
    private static final double GRAVITE = 1500;

    // Vitesse verticale initiale pour un saut
    private static final double VITESSE_SAUT = -500;

    private final Input input;
    private final double ySol;
    private boolean auSol = true;

    // Deux images pour faire une petite animation de marche
    private final Image img1;
    private final Image img2;
    private double tempsAnim = 0;
    private static final double DUREE_CHANGEMENT_IMAGE = 0.25;


    public Camelot(double xDepart, double ySol, Input input) {
        super(xDepart, 0, 0, 0);
        this.input = input;
        this.ySol = ySol;

        img1 = new Image("camelot1.png");
        img2 = new Image("camelot2.png");

        this.largeur = img1.getWidth();
        this.hauteur = img1.getHeight();

        // Place Camelot sur le sol
        this.y = ySol - hauteur;

        // Vitesse horizontale de depart (il avance tout seul)
        this.velocite = new Point2D(VITESSE_CIBLE, 0);
    }

    /**
     * @param dt Temps ecoule depuis la dernière frame (en secondes)
     */
    @Override
    public void update(double dt) {
        double ax = 0;

        // Contrôle gauche / droite
        if (input.estEnfoncee(KeyCode.LEFT)) {
            ax -= ACCEL_CONTROLES;
        }
        if (input.estEnfoncee(KeyCode.RIGHT)) {
            ax += ACCEL_CONTROLES;
        }

        // Si aucune touche horizontale n'est enfoncee, il revient vers la vitesse cible
        if (!input.estEnfoncee(KeyCode.LEFT) && !input.estEnfoncee(KeyCode.RIGHT)) {
            double diff = VITESSE_CIBLE - velocite.getX();
            ax += diff * 2;
        }

        // Gravite vers le bas
        double ay = GRAVITE;
        acceleration = new Point2D(ax, ay);

        // Gestion du saut (SPACE ou UP)
        boolean demandeSaut = input.aEtePresseeCetteFrame(KeyCode.SPACE)
                || input.aEtePresseeCetteFrame(KeyCode.UP);
        if (demandeSaut && auSol) {
            velocite = new Point2D(velocite.getX(), VITESSE_SAUT);
            auSol = false;
        }

        // Intègre l'acceleration pour mettre à jour la vitesse
        velocite = velocite.add(acceleration.multiply(dt));

        // Limite la vitesse horizontale dans [VITESSE_MIN, VITESSE_MAX]
        double vx = velocite.getX();
        if (vx < VITESSE_MIN) {
            vx = VITESSE_MIN;
        }
        if (vx > VITESSE_MAX) {
            vx = VITESSE_MAX;
        }
        velocite = new Point2D(vx, velocite.getY());

        // Mise à jour de la position
        x += velocite.getX() * dt;
        y += velocite.getY() * dt;

        // Collision avec le sol
        if (y + hauteur >= ySol) {
            y = ySol - hauteur;
            velocite = new Point2D(velocite.getX(), 0);
            auSol = true;
        }

        // Avance le temps pour l’animation
        tempsAnim += dt;

        // On remet l'acceleration à zero pour la prochaine frame
        acceleration = Point2D.ZERO;
    }


    //Dessine Camelot à l'ecran en utilisant la camera.
    @Override
    public void draw(GraphicsContext gc, Camera camera, boolean debugCollision) {
        // Choix de l'image selon le temps (petite animation qui alterne entre 2 images)
        Image img;
        if ((int)(tempsAnim / DUREE_CHANGEMENT_IMAGE) % 2 == 0) {
            img = img1;
        } else {
            img = img2;
        }

        // Conversion coordonnees "monde" -> "ecran"
        double ex = camera.mondeVersEcranX(x);
        double ey = camera.mondeVersEcranY(y);

        gc.drawImage(img, ex, ey);

        // Affichage du rectangle de collision en mode debug
        if (debugCollision) {
            gc.setStroke(Color.YELLOW);
            gc.strokeRect(ex, ey, largeur, hauteur);
        }
    } // pas sure, verifier apres

    public double getYSol() {
        return ySol;
    }
}