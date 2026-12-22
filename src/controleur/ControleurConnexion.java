package controleur;

import modele.Modele;
import vue.Navigation;
import vue.VueConnexion;

public class ControleurConnexion {

    static final String MESSAGE_CODE_INVALIDE = "Code invalide. Vérifiez votre code et réessayez.";

    private final Modele modele;
    private final VueConnexion vue;
    private final Navigation navigation;
    private final ControleurEnqueteur controleurEnqueteur;

    public ControleurConnexion(Modele modele, VueConnexion vue, Navigation navigation,
                               ControleurEnqueteur controleurEnqueteur) {
        this.modele = modele;
        this.vue = vue;
        this.navigation = navigation;
        this.controleurEnqueteur = controleurEnqueteur;
        vue.setControleur(this);
    }

    public void afficher() {
        vue.reinitialiser();
        navigation.afficherEcran(Navigation.CONNEXION);
    }

    public void valider(String code) {
        if (modele.verifierCode(code)) {
            vue.reinitialiser();
            controleurEnqueteur.afficherListe();
        } else {
            vue.afficherErreur(MESSAGE_CODE_INVALIDE);
        }
    }

    public void retourAccueil() {
        vue.reinitialiser();
        navigation.afficherEcran(Navigation.ACCUEIL);
    }
}
