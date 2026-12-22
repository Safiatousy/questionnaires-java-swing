package modele.questionnaire;

import java.util.List;

import modele.reponse.Reponse;
import modele.reponse.ReponseChoix;

public class QuestionChoixUnique extends QuestionFermee {

    private static final long serialVersionUID = 1L;

    public QuestionChoixUnique(String intitule, boolean obligatoire, List<String> propositions) {
        super(intitule, obligatoire, propositions);
    }

    @Override
    public String getType() {
        return CHOIX_UNIQUE;
    }

    @Override
    public boolean accepte(Reponse r) {
        return selectionValide(r) && ((ReponseChoix) r).getSelection().size() == 1;
    }
}
