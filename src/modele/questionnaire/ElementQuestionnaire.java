package modele.questionnaire;

import java.io.Serializable;
import java.util.List;

import modele.reponse.Soumission;

/**
 * Composant du patron Composite : une Section (composite) ou une Question (feuille).
 * verifier(), getQuestions() et compterQuestions() se propagent récursivement.
 */
public abstract class ElementQuestionnaire implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Vérifie les réponses de la soumission et renvoie la liste des erreurs (vide si tout est valide). */
    public abstract List<String> verifier(Soumission s);

    /** Toutes les questions de cet élément, dans l'ordre d'affichage. */
    public abstract List<Question> getQuestions();

    /** Nombre de questions contenues dans cet élément. */
    public abstract int compterQuestions();
}
