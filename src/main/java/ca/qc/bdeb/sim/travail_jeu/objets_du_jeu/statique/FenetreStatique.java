package ca.qc.bdeb.sim.travail_jeu.objets_du_jeu.statique;

import ca.qc.bdeb.sim.travail_jeu.Camera;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class FenetreStatique extends ObjetImmobileCollision {

    private final boolean maisonAbonnee; // true = maison abonnee (mauvaise cible)
    private boolean brisee = false;

    private final Image imgNormale;
    private final Image imgBriseeRouge;  // fenêtre brisee d’une maison abonnee (mauvais coup)
    private final Image imgBriseeVerte;  // fenêtre brisee d’une maison NON abonnee (bon coup)

    public FenetreStatique(double x, double y, boolean maisonAbonnee) {
        super(x, y, 159, 130);
        this.maisonAbonnee = maisonAbonnee;

        imgNormale = new Image("fenetre.png");
        imgBriseeRouge = new Image("fenetre-brisee-rouge.png");
        imgBriseeVerte = new Image("fenetre-brisee-vert.png");
    }

    @Override
    protected void dessiner(GraphicsContext gc, Camera camera) {
        double ex = camera.mondeVersEcranX(x);
        double ey = camera.mondeVersEcranY(y);

        // Par defaut : fenêtre intacte
        Image img = imgNormale;

        // Choix de l'image si brisee
        if (brisee) {
            // Maison abonnee = erreur .> rouge
            if (maisonAbonnee) {
                img = imgBriseeRouge;
            }
            // Maison NON abonnee = bon choix -> vert
            else {
                img = imgBriseeVerte;
            }
        }

        gc.drawImage(img, ex, ey, largeur, hauteur);
    }

    public boolean isMaisonAbonnee() {
        return maisonAbonnee;
    }

    public boolean isBrisee() {
        return brisee;
    }

    public void briser() {
        this.brisee = true;
    }
}