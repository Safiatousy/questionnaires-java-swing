package controleur;

import modele.Modele;
import vue.Navigation;
import vue.VueAccueil;

public class ControleurAccueil {

    private final Modele modele;
    private final VueAccueil vue;
    private final Navigation navigation;
    private final ControleurConnexion controleurConnexion;
    private final ControleurParticipant controleurParticipant;

    public ControleurAccueil(Modele modele, VueAccueil vue, Navigation navigation,
                             ControleurConnexion controleurConnexion,
                             ControleurParticipant controleurParticipant) {
        this.modele = modele;
        this.vue = vue;
        this.navigation = navigation;
        this.controleurConnexion = controleurConnexion;
        this.controleurParticipant = controleurParticipant;
        vue.setControleur(this);
    }

    public Modele getModele() {
        return modele;
    }

    public void afficher() {
        vue.afficher();
        navigation.afficherEcran(Navigation.ACCUEIL);
    }

    /** Le code d'accès est redemandé à chaque entrée dans l'espace enquêteur. */
    public void choisirEnqueteur() {
        controleurConnexion.afficher();
    }

    /** Chaque entrée depuis l'accueil est considérée comme une nouvelle personne. */
    public void choisirParticipant() {
        controleurParticipant.commencerSession();
    }
}
