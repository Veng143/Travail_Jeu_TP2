module ca.qc.bdeb.sim.travail_jeu {
    requires javafx.controls;
    requires javafx.fxml;


    opens ca.qc.bdeb.sim.travail_jeu to javafx.fxml;
    exports ca.qc.bdeb.sim.travail_jeu;
}