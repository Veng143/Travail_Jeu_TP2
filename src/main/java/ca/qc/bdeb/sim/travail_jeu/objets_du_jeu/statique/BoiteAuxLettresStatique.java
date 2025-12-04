package ca.qc.bdeb.sim.travail_jeu.objets_du_jeu.statique;

import ca.qc.bdeb.sim.travail_jeu.Camera;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class BoiteAuxLettresStatique extends ObjetImmobileCollision {

    // etat visuel de la boîte selon le journal reçu
    public enum EtatBoite {
        NORMALE,
        BON_JOURNAL,
        MAUVAIS_JOURNAL
    }

    private final boolean maisonAbonnee; // true si cette maison doit recevoir un journal
    private EtatBoite etat = EtatBoite.NORMALE;

    private final Image imgNormale;
    private final Image imgVerte;
    private final Image imgRouge;

    public BoiteAuxLettresStatique(double x, double y, boolean maisonAbonnee) {
        super(x, y, 81, 76);
        this.maisonAbonnee = maisonAbonnee;

        imgNormale = new Image("boite-aux-lettres.png");
        imgVerte = new Image("boite-aux-lettres-vert.png");
        imgRouge = new Image("boite-aux-lettres-rouge.png");
    }

    @Override
    protected void dessiner(GraphicsContext gc, Camera camera) {
        double ex = camera.mondeVersEcranX(x);
        double ey = camera.mondeVersEcranY(y);

        // Choix de l'image selon l'etat actuel
        Image img = imgNormale;
        if (etat == EtatBoite.BON_JOURNAL) {
            img = imgVerte;
        } else if (etat == EtatBoite.MAUVAIS_JOURNAL) {
            img = imgRouge;
        }

        gc.drawImage(img, ex, ey, largeur, hauteur);
    }

    public boolean isMaisonAbonnee() {
        return maisonAbonnee;
    }

    public EtatBoite getEtat() {
        return etat;
    }

    public void setEtat(EtatBoite etat) {
        this.etat = etat;
    }
}