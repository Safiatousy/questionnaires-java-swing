package modele;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import modele.questionnaire.Proposition;
import modele.questionnaire.Question;

/** Résultats d'un questionnaire, construits par Modele.calculerResultats(). */
public class Resultats {

    private final int nombreReponses;
    private final Map<Proposition, Integer> selections;
    private final Map<Question, List<String>> textes;

    Resultats(int nombreReponses, Map<Proposition, Integer> selections,
              Map<Question, List<String>> textes) {
        this.nombreReponses = nombreReponses;
        this.selections = new HashMap<>(selections);
        this.textes = new HashMap<>(textes);
    }

    public int getNombreReponses() {
        return nombreReponses;
    }

    /** Nombre de fois où la proposition a été sélectionnée (0 si inconnue). */
    public int getSelections(Proposition p) {
        return selections.getOrDefault(p, 0);
    }

    /** Réponses textuelles à une question ouverte (liste vide si aucune). */
    public List<String> getTextes(Question q) {
        return Collections.unmodifiableList(textes.getOrDefault(q, List.of()));
    }
}
