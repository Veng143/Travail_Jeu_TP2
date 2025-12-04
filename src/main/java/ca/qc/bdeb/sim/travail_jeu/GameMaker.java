package ca.qc.bdeb.sim.travail_jeu;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;

/**
 * Classe principale qui gère le Canvas, l'Input et la boucle de jeu.
 * C'est elle qui appelle update() et draw() à chaque frame.
 */
public class GameMaker extends Pane {

    private final Canvas canvas;           // Surface où on dessine
    private final GraphicsContext gc;      // Objet pour dessiner
    private final Input input;             // Gestion du clavier
    private final Partie partie;           // Contient toute la logique du jeu

    private AnimationTimer timer;          // Boucle de jeu JavaFX
    private long dernierTempsNano = 0;     // Pour calculer dt

    /**
     * Initialise le game maker : canvas, input et la partie.
     */
    public GameMaker(double largeur, double hauteur) {

        // Canvas où tout est dessine
        this.canvas = new Canvas(largeur, hauteur);
        this.gc = canvas.getGraphicsContext2D();

        // Gestion des touches
        this.input = new Input();

        // Partie = logique, objets, HUD, collisions, etc.
        this.partie = new Partie(gc, input, largeur, hauteur);

        // Ajout du canvas dans le Pane
        getChildren().add(canvas);
    }

    public Input getInput() {
        return input;
    }

    /**
     * Demarre la boucle de jeu (appelee environ 60 fois/sec).
     */
    public void demarrerJeu() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {

                // Première frame : on initialise
                if (dernierTempsNano == 0) {
                    dernierTempsNano = now;
                    return;
                }

                // Temps ecoule en secondes
                double dt = (now - dernierTempsNano) / 1_000_000_000.0;
                dernierTempsNano = now;

                // Mise à jour + dessin
                partie.update(dt);
                partie.draw();

                // Nettoie les inputs presses seulement pour cette frame
                input.finDeFrame();
            }
        };

        timer.start();
    }
}