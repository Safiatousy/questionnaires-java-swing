package modele.reponse;

public class ReponseTexte extends Reponse {

    private static final long serialVersionUID = 1L;

    private final String texte;

    public ReponseTexte(String texte) {
        this.texte = texte == null ? "" : texte.trim();
    }

    @Override
    public boolean estVide() {
        return texte.isEmpty();
    }

    public String getTexte() {
        return texte;
    }
}
