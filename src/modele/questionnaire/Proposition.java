package modele.questionnaire;

import java.io.Serializable;

/**
 * Proposition d'une question fermée. L'égalité est l'identité : deux propositions
 * de même libellé dans deux questions restent distinctes.
 */
public class Proposition implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String libelle;

    public Proposition(String libelle) {
        if (libelle == null || libelle.isBlank()) {
            throw new IllegalArgumentException("Le libellé de la proposition est obligatoire.");
        }
        this.libelle = libelle.trim();
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
