package ca.qc.bdeb.sim.travail_jeu;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class MainJavaFX extends Application {

    public static final double LARGEUR_ECRAN = 900;
    public static final double HAUTEUR_ECRAN = 580;

    @Override
    public void start(Stage primaryStage) {

        // Creation du moteur de jeu (canvas, input, partie, boucle)
        GameMaker gameView = new GameMaker(LARGEUR_ECRAN, HAUTEUR_ECRAN);

        Scene scene = new Scene(gameView);

        // Gestion des touches du clavier
        scene.setOnKeyPressed(e -> gameView.getInput().handleKeyPressed(e.getCode()));
        scene.setOnKeyReleased(e -> gameView.getInput().handleKeyReleased(e.getCode()));

        primaryStage.setTitle("Camelot à velo");

        // Chargement de l'icône de la fenêtre (facultatif)
        try {
            Image icon = new Image("journal.png");

            primaryStage.getIcons().add(icon);
        } catch (Exception e) {
            // Si l'icône est introuvable, on continue sans rien afficher
        }

        primaryStage.setResizable(false);
        primaryStage.setScene(scene);
        primaryStage.show();

        // Debut de la boucle de jeu
        gameView.demarrerJeu();
    }

    public static void main(String[] args) {
        launch(args);
    }
}