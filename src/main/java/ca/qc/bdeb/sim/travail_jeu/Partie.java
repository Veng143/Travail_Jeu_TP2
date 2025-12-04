package ca.qc.bdeb.sim.travail_jeu;

import ca.qc.bdeb.sim.travail_jeu.objets_du_jeu.dynamique.Camelot;
import ca.qc.bdeb.sim.travail_jeu.objets_du_jeu.dynamique.Journal;
import ca.qc.bdeb.sim.travail_jeu.objets_du_jeu.statique.BoiteAuxLettresStatique;
import ca.qc.bdeb.sim.travail_jeu.objets_du_jeu.statique.EffetDeParticules;
import ca.qc.bdeb.sim.travail_jeu.objets_du_jeu.statique.FenetreStatique;
import ca.qc.bdeb.sim.travail_jeu.objets_du_jeu.statique.MaisonStatique;
import javafx.application.Platform;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;


//Gère une partie complète : niveaux, objets, HUD, collisions, etc.
public class Partie {

    // Differents etats du jeu (ecrans)
    private enum EtatJeu {
        ECRAN_NIVEAU,
        EN_JEU,
        ECRAN_FIN
    }

    private final GraphicsContext gc;
    private final Input input;
    private final double largeurEcran;
    private final double hauteurEcran;

    private final Camera camera;

    private Camelot camelot;
    private final List<Journal> journaux = new ArrayList<>();
    private final List<MaisonStatique> maisons = new ArrayList<>();
    private final List<EffetDeParticules> particules = new ArrayList<>();

    private final Image imgBrique;
    private final Image imgIconeDollar;
    private final Image imgIconeJournal;
    private final Image imgIconeMaison;

    private int niveau = 1;
    private EtatJeu etat = EtatJeu.ECRAN_NIVEAU;
    private double tempsEtat = 0;

    private final Random random = new Random();

    private int nbJournauxInventaire = 0;
    private double masseJournalCourant = 1.5;

    private int argentTotal = 0;

    private double xFinNiveau;
    private final double ySol;

    private double tempsDepuisDernierLancer = 1;
    private static final double DELAI_LANCER = 0.5;

    // Options de debug (les points)
    private boolean debugCollision = false;
    private boolean afficherChamp = false;
    private boolean modeTestParticules = false;

    // Constructeur d'une partie.
    public Partie(GraphicsContext gc, Input input, double largeurEcran, double hauteurEcran) {
        this.gc = gc;
        this.input = input;
        this.largeurEcran = largeurEcran;
        this.hauteurEcran = hauteurEcran;

        this.ySol = hauteurEcran;
        this.camera = new Camera(largeurEcran);

        // Chargement des images du HUD et du fond
        this.imgBrique       = new Image("brique.png");
        this.imgIconeDollar  = new Image("icone-dollar.png");
        this.imgIconeJournal = new Image("icone-journal.png");
        this.imgIconeMaison  = new Image("icone-maison.png");

        demarrerNouveauNiveau(true);
    }

    //Mise à jour principale appelee à chaque frame.
    public void update(double dt) {
        gererTouchesDebug();

        switch (etat) { //reminder to self : Continue ca apres dejeuner, delete later
            case ECRAN_NIVEAU:
                tempsEtat += dt;
                if (tempsEtat >= 3) {
                    etat = EtatJeu.EN_JEU;
                    tempsEtat = 0;
                }
                break;

            case EN_JEU:
                updateEnJeu(dt);
                break;

            case ECRAN_FIN:
                tempsEtat += dt;
                if (tempsEtat >= 3) {
                    niveau = 1;
                    argentTotal = 0;
                    demarrerNouveauNiveau(true);
                    etat = EtatJeu.ECRAN_NIVEAU;
                    tempsEtat = 0;
                }
                break;
        }
    }

    //Mise à jour quand le joueur est en train de jouer (EN_JEU).
    private void updateEnJeu(double dt) {
        tempsDepuisDernierLancer += dt;

        camelot.update(dt);

        // La camera suit Camelot
        camera.suivreCamelot(camelot.getX() + camelot.getLargeur() / 2.0);

        // Gestion des tirs de journaux
        gererLancers();

        // Applique champ electrique + gravite sur chaque journal
        for (Journal j : journaux) {
            Point2D centre = new Point2D(j.getCentreX(), j.getCentreY());
            Point2D champ = calculerChampElectrique(centre);
            Point2D accelChamp = champ.multiply(Journal.CHARGE / j.masse);
            j.appliquerForces(accelChamp);
        }

        // Mise à jour des journaux
        for (Journal j : journaux) {
            j.update(dt);
        }

        // Collisions + nettoyage
        gererCollisions();
        nettoyerJournauxHorsEcran();

        // Camelot atteint la fin du niveau
        if (camelot.getX() > xFinNiveau) {
            niveau++;
            demarrerNouveauNiveau(false);
            etat = EtatJeu.ECRAN_NIVEAU;
            tempsEtat = 0;
        }

        // Plus de journaux et aucun en vol → fin de partie
        if (nbJournauxInventaire <= 0 && journaux.isEmpty()) {
            etat = EtatJeu.ECRAN_FIN;
            tempsEtat = 0;
        }
    }

    //Dessine l'ecran correspondant à l'etat du jeu.
    public void draw() {
        switch (etat) {
            case ECRAN_NIVEAU:
                dessinerEcranNiveau();
                break;

            case EN_JEU:
                dessinerJeu();
                break;

            case ECRAN_FIN:
                dessinerEcranFin();
                break;
        }
    }

    //Dessine le jeu pendant la partie.
    private void dessinerJeu() {
        dessinerFondBriques();

        if (afficherChamp) {
            dessinerChampElectrique();
        }

        for (MaisonStatique m : maisons) {
            m.draw(gc, camera, debugCollision);
        }

        for (EffetDeParticules p : particules) {
            p.draw(gc, camera, debugCollision);
        }

        for (Journal j : journaux) {
            j.draw(gc, camera, debugCollision);
        }

        camelot.draw(gc, camera, debugCollision);

        dessinerHUD();
    }

    // Comme getFontMetrics n’existe pas, on centre « approximativement ».
    private void dessinerTexteCentre(String texte, double y, double taille, Color couleur) {
        gc.setFont(Font.font(taille));
        gc.setFill(couleur);
        // approx : largeur ≈ nb caractères * (taille * 0.6)
        double approxLargeur = texte.length() * taille * 0.6;
        double x = (largeurEcran - approxLargeur) / 2.0;
        gc.fillText(texte, x, y);
    }

    private void dessinerEcranNiveau() {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, largeurEcran, hauteurEcran);

        dessinerTexteCentre("Niveau " + niveau, hauteurEcran / 2.0, 40, Color.LIMEGREEN);
    }

    private void dessinerEcranFin() {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, largeurEcran, hauteurEcran);

        dessinerTexteCentre("Partie terminee !", hauteurEcran / 2.0 - 30, 36, Color.RED);
        dessinerTexteCentre("Argent total : " + argentTotal + " $",
                hauteurEcran / 2.0 + 20, 24, Color.WHITE);
    }


    //Dessine le fond en briques qui se repète sur toute la largeur du niveau.

    private void dessinerFondBriques() {
        gc.setFill(Color.BLACK);
        gc.fillRect(
                camera.mondeVersEcranX(camera.getX()),
                0,
                camera.mondeVersEcranX(camera.getX() + largeurEcran),
                hauteurEcran
        );

        double w = imgBrique.getWidth();
        double h = imgBrique.getHeight();

        double startX = Math.floor(camera.getX() / w) * w;
        double endX = camera.getX() + largeurEcran;

        for (double x = startX; x < endX; x += w) {
            for (double y = 0; y < hauteurEcran; y += h) {
                double ex = camera.mondeVersEcranX(x);
                gc.drawImage(imgBrique, ex, y);
            }
        }
    }


    //Affiche les infos du joueur en haut de l'ecran (journaux, argent, maisons).
    private void dessinerHUD() {
        gc.setFont(Font.font(18));

        double y = 20;

        // Bandeau en haut
        double hauteurBandeau = 35;
        double largeurBandeau = largeurEcran;

        gc.setFill(new Color(0.2, 0.2, 0.2, 0.5)); // gris semi-transparent
        gc.fillRect(0, 0, largeurBandeau, hauteurBandeau);

        // Journaux restants
        double xJournal = 10;
        gc.drawImage(imgIconeJournal, xJournal, y - 16, 24, 24);
        gc.setFill(Color.WHITE);
        gc.fillText(Integer.toString(nbJournauxInventaire), xJournal + 28, y);

        // Argent
        double xArgent = xJournal + 90;
        gc.drawImage(imgIconeDollar, xArgent, y - 16, 24, 24);
        gc.fillText(Integer.toString(argentTotal), xArgent + 28, y);

        // Maisons à livrer
        double xMaison = xArgent + 110;
        gc.drawImage(imgIconeMaison, xMaison, y - 16, 24, 24);

        String texteMaisons = obtenirTexteMaisonsAbonnees();
        gc.fillText(texteMaisons, xMaison + 28, y);
    }


    //Retourne une chaîne avec les numeros des maisons abonnees (à livrer).
    //Exemple : "138 142 144 150..."

    private String obtenirTexteMaisonsAbonnees() {
        String texte = "";

        for (MaisonStatique m : maisons) {
            if (m.isAbonnee()) {
                if (!texte.isEmpty()) {
                    texte = texte + " ";
                }
                texte = texte + m.getAdresse();
            }
        }

        return texte;
    }

    // -------------------------------------------------------
    // Niveaux
    // -------------------------------------------------------


    //Prepare un nouveau niveau (reinitialise les listes, Camelot, particules, etc.).

    private void demarrerNouveauNiveau(boolean depuisDebut) {
        journaux.clear();
        maisons.clear();
        particules.clear();

        if (depuisDebut) {
            nbJournauxInventaire = 0;
        }
        nbJournauxInventaire += 12;

        masseJournalCourant = 1.0 + random.nextDouble();

        input.finDeFrame();
        camelot = new Camelot(200, ySol, input);

        genererMaisons();

        double derniereX = maisons.get(maisons.size() - 1).getX();
        xFinNiveau = derniereX + 1.5 * largeurEcran;

        genererParticules();

        camera.suivreCamelot(camelot.getX());
    }


    //Cree toutes les maisons du niveau avec une adresse, une boîte et des fenêtres.
    private void genererMaisons() {
        int nbMaisons = 12;
        int adresse = 100 + random.nextInt(851); // 100–950

        for (int i = 0; i < nbMaisons; i++) {
            double xMaison = 1300.0 * (i + 1);
            boolean abonnee = random.nextBoolean();

            double yBoite = hauteurEcran * (0.2 + 0.5 * random.nextDouble());

            int nbFenetres = random.nextInt(3);
            boolean fenG = false;
            boolean fenD = false;

            if (nbFenetres == 1) {
                if (random.nextBoolean()) {
                    fenG = true;
                } else {
                    fenD = true;
                }
            } else if (nbFenetres == 2) {
                fenG = true;
                fenD = true;
            }

            MaisonStatique m = new MaisonStatique(
                    xMaison,
                    ySol,
                    adresse,
                    abonnee,
                    yBoite,
                    fenG,
                    fenD
            );
            maisons.add(m);

            adresse += 2;
        }
    }


    //Genère les particules du champ electrique (aleatoires ou en mode test).

    private void genererParticules() {
        int nb = Math.min((niveau - 1) * 30, 400);
        if (nb <= 0) {
            return;
        }

        if (modeTestParticules) {
            genererParticulesTest(nb);
            return;
        }

        for (int i = 0; i < nb; i++) {
            double x = random.nextDouble() * xFinNiveau;
            double y = random.nextDouble() * hauteurEcran;
            Color c = Color.hsb(random.nextDouble() * 360, 1, 1);
            particules.add(new EffetDeParticules(x, y, c));
        }
    }

    private void genererParticulesTest(int nb) {
        particules.clear();
        double y1 = 10;
        double y2 = hauteurEcran - 10;

        for (double x = 0; x <= xFinNiveau; x += 50) {
            Color c1 = Color.hsb(random.nextDouble() * 360, 1, 1);
            Color c2 = Color.hsb(random.nextDouble() * 360, 1, 1);
            particules.add(new EffetDeParticules(x, y1, c1));
            particules.add(new EffetDeParticules(x, y2, c2));
            if (particules.size() >= nb) {
                break;
            }
        }
    }

    //Calcule le champ electrique resultant à une position donnee.
    private Point2D calculerChampElectrique(Point2D position) {
        double ex = 0;
        double ey = 0;

        for (EffetDeParticules p : particules) {
            double dx = position.getX() - p.getCentreX();
            double dy = position.getY() - p.getCentreY();
            double dist2 = dx * dx + dy * dy;
            if (dist2 < 1) {
                dist2 = 1;
            }
            double dist = Math.sqrt(dist2);

            double coeff = EffetDeParticules.K_COULOMB * EffetDeParticules.CHARGE / dist2;

            ex += coeff * dx / dist;
            ey += coeff * dy / dist;
        }
        return new Point2D(ex, ey);
    }

    //Dessine le champ electrique sous forme de flèches (vecteurs).
    private void dessinerChampElectrique() {
        double pas = 50;
        double largeurNiveau = (1300 * 12.5);

        for (double ex = 0; ex < largeurNiveau; ex += pas) {
            for (double ey = 0; ey < hauteurEcran; ey += pas) {
                double mondeX = camera.mondeVersEcranX(ex);
                double mondeY = ey;
                Point2D champ = calculerChampElectrique(new Point2D(ex, ey));

                dessinerVecteurForce(new Point2D(mondeX, mondeY), champ);
            }
        }
    }

    // Version locale des methodes de dessin de vecteurs (inspiree de UtilitairesDessins).
    private void dessinerVecteurForce(Point2D origineEcran, Point2D vecteur) {
        if (Double.isNaN(vecteur.getX())) {
            return;
        }

        double longueurMax = 80;
        double forceMax = 80;

        double pourcentage = Math.min(Math.max(vecteur.magnitude(), 0), forceMax) / forceMax;

        Point2D v = vecteur.normalize().multiply(pourcentage * longueurMax);
        dessinerVecteur(origineEcran, v);
    }

    private void dessinerVecteur(Point2D origineEcran, Point2D vecteur) {
        final double rayon = 1.5;
        Point2D finEcran = origineEcran.add(vecteur);

        gc.save();
        gc.setStroke(Color.CORAL);
        gc.setFill(Color.CORAL);
        gc.setLineWidth(2);

        gc.fillOval(
                origineEcran.getX() - rayon, origineEcran.getY() - rayon,
                rayon * 2, rayon * 2
        );

        if (vecteur.dotProduct(vecteur) < rayon * rayon) {
            gc.restore();
            return;
        }

        gc.strokeLine(
                origineEcran.getX(), origineEcran.getY(),
                finEcran.getX(), finEcran.getY()
        );

        gc.translate(finEcran.getX(), finEcran.getY());
        gc.rotate(Math.toDegrees(Math.atan2(vecteur.getY(), vecteur.getX())));
        gc.fillPolygon(
                new double[]{0, 10, 0},
                new double[]{-10, 0, 10},
                3
        );

        gc.restore();
    }

    //Gère le lancer de journaux (touches Z et X, eventuellement avec SHIFT).
    private void gererLancers() {
        if (tempsDepuisDernierLancer < DELAI_LANCER) {
            return;
        }
        if (nbJournauxInventaire <= 0) {
            return;
        }

        boolean lancerZ = input.aEtePresseeCetteFrame(KeyCode.Z);
        boolean lancerX = input.aEtePresseeCetteFrame(KeyCode.X);
        if (!lancerZ && !lancerX) {
            return;
        }

        Point2D quantiteMouvement;
        if (lancerZ) {
            quantiteMouvement = new Point2D(900, -900);
        } else {
            quantiteMouvement = new Point2D(150, -1100);
        }

        if (input.estEnfoncee(KeyCode.SHIFT)) {
            quantiteMouvement = quantiteMouvement.multiply(1.5);
        }

        // v = p / m
        Point2D vLancer = quantiteMouvement.multiply(1.0 / masseJournalCourant);
        Point2D vInitiale = camelot.getVelocite().add(vLancer);

        double x = camelot.getCentreX() - 52 / 2.0;
        double y = camelot.getCentreY() - 31 / 2.0;

        Journal j = new Journal(x, y, vInitiale, masseJournalCourant);
        journaux.add(j);

        nbJournauxInventaire--;
        tempsDepuisDernierLancer = 0;
    }


    //Supprime les journaux marques pour destruction ou trop loin de la camera.
    private void nettoyerJournauxHorsEcran() {
        Iterator<Journal> it = journaux.iterator();
        while (it.hasNext()) {
            Journal j = it.next();
            if (j.isADetruire()) {
                it.remove();
                continue;
            }

            double cx = j.getCentreX();
            double cy = j.getCentreY();

            if (cx < camera.getX() - largeurEcran
                    || cx > camera.getX() + 2 * largeurEcran
                    || cy > hauteurEcran + 200) {
                it.remove();
            }
        }
    }


    //Gère les collisions des journaux avec les boîtes aux lettres et les fenêtres.
    private void gererCollisions() {
        for (Journal j : journaux) {
            Rectangle2D rectJ = j.getRectangleCollision();

            for (MaisonStatique m : maisons) {
                BoiteAuxLettresStatique boite = m.getBoite();

                // Collision avec la boîte aux lettres
                if (rectJ.intersects(boite.getRectangleCollision())) {
                    if (boite.getEtat() == BoiteAuxLettresStatique.EtatBoite.NORMALE) {
                        if (boite.isMaisonAbonnee()) {
                            boite.setEtat(BoiteAuxLettresStatique.EtatBoite.BON_JOURNAL);
                            argentTotal += 1;
                        } else {
                            boite.setEtat(BoiteAuxLettresStatique.EtatBoite.MAUVAIS_JOURNAL);
                        }
                    }
                    j.setADetruire(true);
                    break;
                }

                // Collision avec les fenêtres
                for (FenetreStatique f : m.getFenetres()) {
                    if (rectJ.intersects(f.getRectangleCollision())) {
                        if (!f.isBrisee()) {
                            f.briser();
                            if (f.isMaisonAbonnee()) {
                                argentTotal -= 2;
                            } else {
                                argentTotal += 2;
                            }
                        }
                        j.setADetruire(true);
                        break;
                    }
                }
            }
        }
    }

    //Raccourcis claviers pour tester et deboguer le jeu.
    private void gererTouchesDebug() {
        if (input.aEtePresseeCetteFrame(KeyCode.D)) {
            debugCollision = !debugCollision;
        }
        if (input.aEtePresseeCetteFrame(KeyCode.Q)) {
            nbJournauxInventaire += 10;
        }
        if (input.aEtePresseeCetteFrame(KeyCode.K)) {
            nbJournauxInventaire = 0;
        }
        if (input.aEtePresseeCetteFrame(KeyCode.L)) {
            niveau++;
            demarrerNouveauNiveau(false);
            etat = EtatJeu.ECRAN_NIVEAU;
            tempsEtat = 0;
        }
        if (input.aEtePresseeCetteFrame(KeyCode.F)) {
            afficherChamp = !afficherChamp;
        }
        if (input.aEtePresseeCetteFrame(KeyCode.I)) {
            modeTestParticules = !modeTestParticules;
            particules.clear();
            genererParticules();
        }
        if (input.aEtePresseeCetteFrame(KeyCode.ESCAPE)) {
            Platform.exit();
        }
    }
}