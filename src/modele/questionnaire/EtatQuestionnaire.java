package modele.questionnaire;

public enum EtatQuestionnaire {
    BROUILLON("Brouillon"),
    OUVERT("Ouvert"),
    CLOTURE("Clos");

    private final String libelle;

    EtatQuestionnaire(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
