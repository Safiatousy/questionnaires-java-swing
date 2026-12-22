package modele;

import java.util.HashSet;
import java.util.Set;

import modele.questionnaire.Questionnaire;

/**
 * Passage d'un participant, de son entrée depuis l'accueil jusqu'à son retour à l'accueil.
 * Pendant une session, un participant ne peut répondre qu'une seule fois à chaque questionnaire.
 * Revenir à l'accueil termine la session : la personne suivante en commence une nouvelle.
 * (Les soumissions restent anonymes : rien de la session n'est enregistré dans les fichiers.)
 */
public class SessionParticipant {

    private final Set<String> questionnairesRepondus = new HashSet<>();

    public boolean aRepondu(Questionnaire q) {
        return q != null && questionnairesRepondus.contains(q.getId());
    }

    void enregistrerReponse(Questionnaire q) {
        questionnairesRepondus.add(q.getId());
    }

    public int nombreQuestionnairesRepondus() {
        return questionnairesRepondus.size();
    }
}
