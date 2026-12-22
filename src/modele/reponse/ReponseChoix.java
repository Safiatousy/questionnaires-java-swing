package modele.reponse;

import java.util.List;

import modele.questionnaire.Proposition;

public class ReponseChoix extends Reponse {

    private static final long serialVersionUID = 1L;

    private final List<Proposition> selection;

    public ReponseChoix(List<Proposition> selection) {
        this.selection = selection == null ? List.of() : List.copyOf(selection);
    }

    @Override
    public boolean estVide() {
        return selection.isEmpty();
    }

    public List<Proposition> getSelection() {
        return selection;
    }
}
