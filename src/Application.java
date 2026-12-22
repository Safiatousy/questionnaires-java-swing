import java.nio.file.Path;

import javax.swing.SwingUtilities;

import controleur.ControleurAccueil;
import controleur.ControleurConnexion;
import controleur.ControleurEnqueteur;
import controleur.ControleurParticipant;
import controleur.ControleurResultats;
import modele.Modele;
import vue.FenetrePrincipale;
import vue.VueAccueil;
import vue.VueConnexion;
import vue.VueEnqueteur;
import vue.VueParticipant;
import vue.VueResultats;

/** Point d'entrée : crée le modèle, les vues, les contrôleurs, puis affiche l'accueil. */
public class Application {

    /** Dossier des fichiers de questionnaires (un fichier .ser par questionnaire). */
    private static final Path DOSSIER_DONNEES = Path.of("donnees");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FenetrePrincipale.preparerApparence(); // avant la création des vues
            Modele modele = new Modele(DOSSIER_DONNEES);
            modele.charger();

            VueAccueil vueAccueil = new VueAccueil();
            VueConnexion vueConnexion = new VueConnexion();
            VueEnqueteur vueEnqueteur = new VueEnqueteur();
            VueParticipant vueParticipant = new VueParticipant();
            VueResultats vueResultats = new VueResultats();
            FenetrePrincipale fenetre = new FenetrePrincipale(
                    vueAccueil, vueConnexion, vueEnqueteur, vueParticipant, vueResultats);

            ControleurResultats cResultats = new ControleurResultats(modele, vueResultats, fenetre);
            ControleurEnqueteur cEnqueteur = new ControleurEnqueteur(modele, vueEnqueteur, fenetre, cResultats);
            ControleurConnexion cConnexion = new ControleurConnexion(modele, vueConnexion, fenetre, cEnqueteur);
            ControleurParticipant cParticipant = new ControleurParticipant(modele, vueParticipant, fenetre);
            ControleurAccueil cAccueil = new ControleurAccueil(
                    modele, vueAccueil, fenetre, cConnexion, cParticipant);

            cAccueil.afficher();
            fenetre.setVisible(true);
        });
    }
}
