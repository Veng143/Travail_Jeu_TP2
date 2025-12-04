package ca.qc.bdeb.sim.travail_jeu.objets_du_jeu.dynamique;

import ca.qc.bdeb.sim.travail_jeu.Camera;
import ca.qc.bdeb.sim.travail_jeu.ObjetDuJeu;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

public abstract class ObjetMobileDuJeu extends ObjetDuJeu {

    // Vitesse actuelle de l'objet (pixels/seconde)
    protected Point2D velocite;

    // Acceleration actuelle appliquee sur l'objet (pixels/seconde^2)
    protected Point2D acceleration;

    public ObjetMobileDuJeu(double x, double y, double largeur, double hauteur) {
        super(x, y, largeur, hauteur);

        // Par defaut, un objet est immobile
        this.velocite = Point2D.ZERO;
        this.acceleration = Point2D.ZERO;
    }

    public void appliquerAcceleration(Point2D a) {
        this.acceleration = this.acceleration.add(a);
    }

    @Override
    public void update(double dt) {
        // Mise à jour de la vitesse
        velocite = velocite.add(acceleration.multiply(dt));

        // Mise à jour de la position
        x += velocite.getX() * dt;
        y += velocite.getY() * dt;

        // On remet l'acceleration à zero pour la prochaine frame
        acceleration = Point2D.ZERO;
    }

    @Override
    public abstract void draw(GraphicsContext gc, Camera camera, boolean debugCollision);

    public Point2D getVelocite() {
        return velocite;
    }

    public void setVelocite(Point2D velocite) {
        this.velocite = velocite;
    }
}