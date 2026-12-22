package modele.questionnaire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import modele.reponse.Reponse;
import modele.reponse.ReponseChoix;

/** Question à propositions (choix unique ou multiple). Au moins 2 propositions. */
public abstract class QuestionFermee extends Question {

    private static final long serialVersionUID = 1L;

    private final List<Proposition> propositions = new ArrayList<>();

    protected QuestionFermee(String intitule, boolean obligatoire, List<String> libelles) {
        super(intitule, obligatoire);
        if (libelles != null) {
            for (String libelle : libelles) {
                if (libelle != null && !libelle.isBlank()) {
                    propositions.add(new Proposition(libelle));
                }
            }
        }
        if (propositions.size() < 2) {
            throw new IllegalArgumentException(
                    "Une question à choix doit avoir au moins 2 propositions.");
        }
    }

    public void ajouterProposition(Proposition p) {
        if (p == null) {
            throw new IllegalArgumentException("Proposition absente.");
        }
        propositions.add(p);
    }

    public List<Proposition> getPropositions() {
        return Collections.unmodifiableList(propositions);
    }

    /** Vrai si r est un choix non vide dont toutes les propositions appartiennent à cette question. */
    protected boolean selectionValide(Reponse r) {
        return r instanceof ReponseChoix rc
                && !rc.getSelection().isEmpty()
                && propositions.containsAll(rc.getSelection());
    }
}
