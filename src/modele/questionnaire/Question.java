package modele.questionnaire;

import java.util.ArrayList;
import java.util.List;

import modele.reponse.Reponse;
import modele.reponse.Soumission;

/** Feuille du patron Composite. */
public abstract class Question extends ElementQuestionnaire {

    private static final long serialVersionUID = 1L;

    public static final String CHOIX_UNIQUE = "choix unique";
    public static final String CHOIX_MULTIPLE = "choix multiple";
    public static final String OUVERTE = "ouverte";

    private final String intitule;
    private final boolean obligatoire;

    protected Question(String intitule, boolean obligatoire) {
        if (intitule == null || intitule.isBlank()) {
            throw new IllegalArgumentException("L'intitulé de la question est obligatoire.");
        }
        this.intitule = intitule.trim();
        this.obligatoire = obligatoire;
    }

    public String getIntitule() {
        return intitule;
    }

    public boolean estObligatoire() {
        return obligatoire;
    }

    public abstract String getType();

    /** Vrai si la réponse (non vide) respecte les contraintes propres à ce type de question. */
    public abstract boolean accepte(Reponse r);

    @Override
    public List<String> verifier(Soumission s) {
        List<String> erreurs = new ArrayList<>();
        Reponse r = s == null ? null : s.getReponse(this);
        if (r == null || r.estVide()) {
            if (obligatoire) {
                erreurs.add("La question « " + intitule + " » est obligatoire.");
            }
        } else if (!accepte(r)) {
            erreurs.add("Réponse invalide pour la question « " + intitule + " ».");
        }
        return erreurs;
    }

    @Override
    public List<Question> getQuestions() {
        return List.of(this);
    }

    @Override
    public int compterQuestions() {
        return 1;
    }

    @Override
    public String toString() {
        return intitule;
    }
}
