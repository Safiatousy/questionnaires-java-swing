package controleur;

import modele.Modele;
import modele.Resultats;
import modele.questionnaire.Questionnaire;
import vue.Navigation;
import vue.VueResultats;

public class ControleurResultats {

    private final Modele modele;
    private final VueResultats vue;
    private final Navigation navigation;

    public ControleurResultats(Modele modele, VueResultats vue, Navigation navigation) {
        this.modele = modele;
        this.vue = vue;
        this.navigation = navigation;
        vue.setControleur(this);
    }

    /** @return les résultats affichés, ou null si le modèle les refuse (brouillon). */
    public Resultats consulterResultats(Questionnaire q) {
        try {
            Resultats r = modele.calculerResultats(q);
            vue.afficherResultats(q, r);
            navigation.afficherEcran(Navigation.RESULTATS);
            return r;
        } catch (IllegalStateException e) {
            return null;
        }
    }

    public void retour() {
        navigation.afficherEcran(Navigation.ENQUETEUR);
    }
}
