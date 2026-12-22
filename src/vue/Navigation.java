package vue;

/**
 * Changement d'écran. Implémentée par FenetrePrincipale ; les contrôleurs n'en
 * connaissent que l'interface (ce qui permet de les tester sans fenêtre).
 */
public interface Navigation {

    String ACCUEIL = "accueil";
    String CONNEXION = "connexion";
    String ENQUETEUR = "enqueteur";
    String PARTICIPANT = "participant";
    String RESULTATS = "resultats";

    void afficherEcran(String nom);
}
