package ca.qc.bdeb.sim.travail_jeu.objets_du_jeu.statique;

import ca.qc.bdeb.sim.travail_jeu.Camera;
import ca.qc.bdeb.sim.travail_jeu.ObjetDuJeu;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.ArrayList;
import java.util.List;

public class MaisonStatique extends ObjetDuJeu {

    // Petit ajustement pour que la base de la porte soit bien au niveau du sol
    private static final double DECALAGE_PORTE_SOL = 25;

    private final int adresse;
    private final boolean abonnee;

    private final BoiteAuxLettresStatique boite;
    private final List<FenetreStatique> fenetres = new ArrayList<>();

    private final Image imagePorte;

    /**
     * @param xMaison        position X de la maison
     * @param ySol           position Y du sol
     * @param adresse        numero civique de la maison
     * @param abonnee        true si cette maison doit recevoir un journal
     * @param yBoite         position Y de la boîte aux lettres
     * @param fenetreGauche  vrai si on dessine une fenêtre à gauche
     * @param fenetreDroite  vrai si on dessine une fenêtre à droite
     */
    public MaisonStatique(double xMaison, double ySol, int adresse, boolean abonnee, double yBoite, boolean fenetreGauche, boolean fenetreDroite) {
        super(xMaison, 0, 0, 0);
        this.adresse = adresse;
        this.abonnee = abonnee;

        this.imagePorte = new Image("porte.png");

        this.largeur = imagePorte.getWidth();
        this.hauteur = imagePorte.getHeight();

        // Place la porte au sol avec un leger decalage pour coller visuellement
        this.y = ySol - hauteur + DECALAGE_PORTE_SOL;

        // Creation de la boîte aux lettres associee à la maison
        double xBoite = xMaison + 200;
        this.boite = new BoiteAuxLettresStatique(xBoite, yBoite, abonnee);

        // Ajout eventuel des fenêtres
        if (fenetreGauche) {
            fenetres.add(new FenetreStatique(xMaison + 300, 50, abonnee));
        }
        if (fenetreDroite) {
            fenetres.add(new FenetreStatique(xMaison + 600, 50, abonnee));
        }
    }

    @Override
    public void update(double dt) {
        // Maison statique : ne bouge pas
    }

    @Override
    public void draw(GraphicsContext gc, Camera camera, boolean debugCollision) {
        double ex = camera.mondeVersEcranX(x);
        double ey = camera.mondeVersEcranY(y);

        // Dessine la porte
        gc.drawImage(imagePorte, ex, ey);

        // Numero de la maison (plus grand et centre sur la porte)
        gc.setFill(Color.YELLOW);
        gc.setFont(Font.font(28));

        String texte = Integer.toString(adresse);

        // Approximation simple de la largeur du texte pour le centrer
        double approxLargeur = texte.length() * 28 * 0.55;

        double centrePorte = ex + (largeur / 2.0);
        double xTexte = centrePorte - (approxLargeur / 2.0);
        double yTexte = ey + 40;  // Ajuste cette valeur si tu veux plus haut / plus bas

        gc.fillText(texte, xTexte, yTexte);

        // Dessine la boîte aux lettres et les fenêtres
        boite.draw(gc, camera, debugCollision);
        for (FenetreStatique f : fenetres) {
            f.draw(gc, camera, debugCollision);
        }

        // Rectangle de collision visible seulement en mode debug
        if (debugCollision) {
            gc.setStroke(Color.YELLOW);
            gc.strokeRect(ex, ey, largeur, hauteur);
        }
    }

    public int getAdresse() {
        return adresse;
    }

    public boolean isAbonnee() {
        return abonnee;
    }

    public BoiteAuxLettresStatique getBoite() {
        return boite;
    }

    public List<FenetreStatique> getFenetres() {
        return fenetres;
    }


    //Retourne True si cette maison abonnee a reçu le bon journal dans sa boîte.
    public boolean estLivreeCorrectement() {
        return abonnee
                && boite.getEtat() == BoiteAuxLettresStatique.EtatBoite.BON_JOURNAL;
    }
}