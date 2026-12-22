package modele.reponse;

import java.io.Serializable;

public abstract class Reponse implements Serializable {

    private static final long serialVersionUID = 1L;

    public abstract boolean estVide();
}
