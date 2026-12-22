package vue;

import java.awt.CardLayout;
import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/** Fenêtre unique : chaque vue est une carte d'un CardLayout. */
public class FenetrePrincipale extends JFrame implements Navigation {

    private final CardLayout cartes = new CardLayout();
    private final JPanel conteneur = new JPanel(cartes);

    public FenetrePrincipale(VueAccueil accueil, VueConnexion connexion, VueEnqueteur enqueteur,
                             VueParticipant participant, VueResultats resultats) {
        super("Questionnaires UT2J");
        conteneur.add(accueil, ACCUEIL);
        conteneur.add(connexion, CONNEXION);
        conteneur.add(enqueteur, ENQUETEUR);
        conteneur.add(participant, PARTICIPANT);
        conteneur.add(resultats, RESULTATS);
        setContentPane(conteneur);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 680));
        setSize(1320, 860);
        setLocationRelativeTo(null);
    }

    /**
     * À appeler avant de créer les vues : apparence multiplateforme et polices par défaut
     * agrandies (champs, listes, boîtes de dialogue...), dans la même proportion que Style.ECHELLE.
     */
    public static void preparerApparence() {
        try {
            UIManager.put("swing.boldMetal", Boolean.FALSE);
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // apparence par défaut
        }
        UIDefaults defauts = UIManager.getLookAndFeelDefaults();
        for (Object cle : java.util.Collections.list(defauts.keys())) {
            Object valeur = defauts.get(cle);
            if (valeur instanceof FontUIResource f) {
                defauts.put(cle, new FontUIResource(f.deriveFont(Math.round(13 * Style.ECHELLE) * 1f)));
            }
        }
    }

    @Override
    public void afficherEcran(String nom) {
        cartes.show(conteneur, nom);
    }
}
