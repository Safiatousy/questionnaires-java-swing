package modele.questionnaire;

import modele.reponse.Reponse;
import modele.reponse.ReponseTexte;

public class QuestionOuverte extends Question {

    private static final long serialVersionUID = 1L;

    public QuestionOuverte(String intitule, boolean obligatoire) {
        super(intitule, obligatoire);
    }

    @Override
    public String getType() {
        return OUVERTE;
    }

    @Override
    public boolean accepte(Reponse r) {
        return r instanceof ReponseTexte && !r.estVide();
    }
}
