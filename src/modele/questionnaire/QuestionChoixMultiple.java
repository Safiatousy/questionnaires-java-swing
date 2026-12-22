package modele.questionnaire;

import java.util.List;

import modele.reponse.Reponse;

public class QuestionChoixMultiple extends QuestionFermee {

    private static final long serialVersionUID = 1L;

    public QuestionChoixMultiple(String intitule, boolean obligatoire, List<String> propositions) {
        super(intitule, obligatoire, propositions);
    }

    @Override
    public String getType() {
        return CHOIX_MULTIPLE;
    }

    @Override
    public boolean accepte(Reponse r) {
        return selectionValide(r);
    }
}
