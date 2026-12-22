package controleur;

import java.util.List;

import modele.Modele;
import modele.SessionParticipant;
import modele.questionnaire.Question;
import modele.questionnaire.Questionnaire;
import modele.reponse.Reponse;
import modele.reponse.Soumission;
import vue.Navigation;
import vue.VueParticipant;

/**
 * Remplissage et soumission (séquence B). Le contrôleur conserve le questionnaire
 * et la soumission en cours ; la vérification est faite par le modèle.
 */
public class ControleurParticipant {

    private final Modele modele;
    private final VueParticipant vue;
    private final Navigation navigation;
    private Questionnaire courant;
    private Soumission soumission;
    private SessionParticipant session;

    public ControleurParticipant(Modele modele, VueParticipant vue, Navigation navigation) {
        this.modele = modele;
        this.vue = vue;
        this.navigation = navigation;
        vue.setControleur(this);
    }

    public Questionnaire getQuestionnaireCourant() {
        return courant;
    }

    public Soumission getSoumissionCourante() {
        return soumission;
    }

    public SessionParticipant getSession() {
        return session;
    }

    /** Entrée depuis l'accueil : une nouvelle personne commence une nouvelle session. */
    public void commencerSession() {
        session = new SessionParticipant();
        afficherListe();
    }

    public void afficherListe() {
        if (session == null) {
            session = new SessionParticipant();
        }
        courant = null;
        soumission = null;
        vue.afficherListe(modele.getQuestionnairesVisibles(), session);
        navigation.afficherEcran(Navigation.PARTICIPANT);
    }

    public void demanderQuestionnaire(Questionnaire q) {
        try {
            courant = modele.demanderQuestionnaire(q, session);
            soumission = new Soumission();
            vue.afficherQuestionnaire(courant);
        } catch (IllegalStateException e) {
            courant = null;
            soumission = null;
            vue.afficherMessageRefus(e.getMessage());
        }
    }

    public void enregistrerReponse(Question question, Reponse reponse) {
        if (soumission != null) {
            soumission.ajouterReponse(question, reponse);
        }
    }

    public void soumettre() {
        if (courant == null || soumission == null) {
            return;
        }
        List<String> erreurs = modele.soumettre(courant, soumission, session);
        if (erreurs.isEmpty()) {
            soumission = null;
            vue.afficherConfirmation();
        } else {
            vue.afficherErreurs(erreurs);
        }
    }

    /** Abandon : rien n'est enregistré. */
    public void quitter() {
        afficherListe();
    }

    /** Retour à l'accueil : fin de la session de ce participant. */
    public void retourAccueil() {
        courant = null;
        soumission = null;
        session = null;
        navigation.afficherEcran(Navigation.ACCUEIL);
    }
}
