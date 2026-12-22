package controleur;

import java.util.List;

import modele.Modele;
import modele.questionnaire.ElementQuestionnaire;
import modele.questionnaire.Question;
import modele.questionnaire.Questionnaire;
import modele.questionnaire.Section;
import vue.Navigation;
import vue.VueEnqueteur;

/**
 * Relaie les actions de l'enquêteur vers le Modele puis met à jour la vue.
 * Aucune règle métier ici : les refus viennent du modèle (exceptions) et sont affichés.
 */
public class ControleurEnqueteur {

    private final Modele modele;
    private final VueEnqueteur vue;
    private final Navigation navigation;
    private final ControleurResultats controleurResultats;
    private Questionnaire courant;

    public ControleurEnqueteur(Modele modele, VueEnqueteur vue, Navigation navigation,
                               ControleurResultats controleurResultats) {
        this.modele = modele;
        this.vue = vue;
        this.navigation = navigation;
        this.controleurResultats = controleurResultats;
        vue.setControleur(this);
    }

    public Questionnaire getQuestionnaireCourant() {
        return courant;
    }

    public void afficherListe() {
        courant = null;
        vue.afficherQuestionnaires(modele.getQuestionnaires());
        navigation.afficherEcran(Navigation.ENQUETEUR);
    }

    public void seDeconnecter() {
        courant = null;
        navigation.afficherEcran(Navigation.ACCUEIL);
    }

    // ----- Construction -----

    public void creerQuestionnaire(String titre, String description) {
        try {
            courant = modele.creerQuestionnaire(titre, description);
            vue.afficherQuestionnaire(courant);
        } catch (IllegalArgumentException | IllegalStateException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    /** Ouvre l'éditeur sur un brouillon. */
    public void modifier(Questionnaire q) {
        if (!q.estModifiable()) {
            vue.afficherErreur("Seul un brouillon peut être modifié.");
            return;
        }
        courant = q;
        vue.afficherQuestionnaire(q);
    }

    public void ajouterSection(String titre, Section parent) {
        try {
            Section s = modele.ajouterSection(titre, parent);
            vue.afficherSection(s);
        } catch (IllegalArgumentException | IllegalStateException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    public void ajouterQuestion(Section conteneur, String type, String intitule,
                                boolean obligatoire, List<String> propositions) {
        try {
            Question k = modele.ajouterQuestion(conteneur, type, intitule, obligatoire, propositions);
            vue.afficherQuestion(k);
        } catch (IllegalArgumentException | IllegalStateException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    public void deplacer(ElementQuestionnaire e, int position) {
        try {
            modele.deplacer(e, position);
            if (e instanceof Section s) {
                vue.afficherSection(s);
            } else {
                vue.afficherQuestion((Question) e);
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            vue.afficherErreur(ex.getMessage());
        }
    }

    public void retirer(ElementQuestionnaire e) {
        try {
            modele.retirer(e);
            vue.afficherQuestionnaire(courant);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            vue.afficherErreur(ex.getMessage());
        }
    }

    public void enregistrerBrouillon(String titre, String description) {
        try {
            modele.modifierInfos(courant, titre, description);
            afficherListe();
        } catch (IllegalArgumentException | IllegalStateException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    public void ouvrirDepuisEditeur(String titre, String description) {
        try {
            modele.modifierInfos(courant, titre, description);
            modele.ouvrir(courant);
            afficherListe();
        } catch (IllegalArgumentException | IllegalStateException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    // ----- Cycle de vie -----

    public void ouvrir(Questionnaire q) {
        try {
            modele.ouvrir(q);
            afficherListe();
        } catch (IllegalStateException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    public void clore(Questionnaire q) {
        try {
            modele.clore(q);
            afficherListe();
        } catch (IllegalStateException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    public void rouvrir(Questionnaire q) {
        try {
            modele.rouvrir(q);
            afficherListe();
        } catch (IllegalStateException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    /** Suppression (la confirmation est demandée par la vue avant l'appel). */
    public void supprimer(Questionnaire q) {
        try {
            modele.supprimerQuestionnaire(q);
            afficherListe();
        } catch (IllegalArgumentException | java.io.UncheckedIOException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    public void consulterResultats(Questionnaire q) {
        controleurResultats.consulterResultats(q);
    }
}
