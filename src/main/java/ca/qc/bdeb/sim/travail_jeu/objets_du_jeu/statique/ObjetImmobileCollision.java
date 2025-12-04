package ca.qc.bdeb.sim.travail_jeu.objets_du_jeu.statique;

import ca.qc.bdeb.sim.travail_jeu.Camera;
import ca.qc.bdeb.sim.travail_jeu.ObjetDuJeu;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public abstract class ObjetImmobileCollision extends ObjetDuJeu {

    public ObjetImmobileCollision(double x, double y, double largeur, double hauteur) {
        super(x, y, largeur, hauteur);
    }

    @Override
    public void update(double dt) {
        // Rien à faire : cet objet reste fixe
    }

    @Override
    public void draw(GraphicsContext gc, Camera camera, boolean debugCollision) {
        dessiner(gc, camera); // dessin specifique de l'objet

        // Affiche la hitbox seulement en mode debug
        if (debugCollision) {
            double ex = camera.mondeVersEcranX(x);
            double ey = camera.mondeVersEcranY(y);
            gc.setStroke(Color.YELLOW);
            gc.strokeRect(ex, ey, largeur, hauteur);
        }
    }

    protected abstract void dessiner(GraphicsContext gc, Camera camera);
}