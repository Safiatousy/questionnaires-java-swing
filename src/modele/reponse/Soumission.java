package modele.reponse;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import modele.questionnaire.Question;

/**
 * Soumission anonyme : les réponses d'un participant à un questionnaire.
 * États : en cours (modifiable) puis enregistrée (définitive).
 */
public class Soumission implements Serializable {

    private static final long serialVersionUID = 1L;

    private LocalDateTime date = LocalDateTime.now();
    private final Map<Question, Reponse> reponses = new LinkedHashMap<>();
    private boolean enregistree;

    /** Ajoute ou remplace la réponse à une question (null efface la réponse). */
    public void ajouterReponse(Question q, Reponse r) {
        if (enregistree) {
            throw new IllegalStateException("Une soumission enregistrée est définitive.");
        }
        if (q == null) {
            throw new IllegalArgumentException("Question absente.");
        }
        if (r == null) {
            reponses.remove(q);
        } else {
            reponses.put(q, r);
        }
    }

    public Reponse getReponse(Question q) {
        return reponses.get(q);
    }

    public LocalDateTime getDate() {
        return date;
    }

    public boolean estEnregistree() {
        return enregistree;
    }

    /** Appelé par Questionnaire.ajouterSoumission : fige la soumission. */
    public void marquerEnregistree() {
        if (enregistree) {
            throw new IllegalStateException("Soumission déjà enregistrée.");
        }
        enregistree = true;
        date = LocalDateTime.now();
    }
}
