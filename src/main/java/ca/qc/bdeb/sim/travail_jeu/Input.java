package ca.qc.bdeb.sim.travail_jeu;

import javafx.scene.input.KeyCode;

import java.util.HashSet;
import java.util.Set;

public class Input {

    // Ensemble des touches actuellement enfoncees
    private final Set<KeyCode> enfoncees = new HashSet<>();

    // Ensemble des touches pressees UNE SEULE FOIS durant cette frame
    private final Set<KeyCode> presseesCetteFrame = new HashSet<>();

    public void handleKeyPressed(KeyCode code) {

        // Ajoute la touche dans presseesCetteFrame uniquement si elle n'etait pas enfoncee
        // (permet de detecter un "clic" unique)
        if (!enfoncees.contains(code)) {
            presseesCetteFrame.add(code);
        }

        // La touche est maintenant enfoncee
        enfoncees.add(code);
    }

    public void handleKeyReleased(KeyCode code) {
        enfoncees.remove(code);
    }

    public boolean estEnfoncee(KeyCode code) {
        return enfoncees.contains(code);
    }


     //Retourne true si la touche a ete pressee UNE SEULE FOIS

    public boolean aEtePresseeCetteFrame(KeyCode code) {
        return presseesCetteFrame.contains(code);
    }

    public void finDeFrame() {
        presseesCetteFrame.clear();
    }
}