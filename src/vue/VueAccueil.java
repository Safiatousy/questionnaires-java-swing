package vue;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import controleur.ControleurAccueil;

/** Écran d'accueil : choix du rôle. */
public class VueAccueil extends JPanel {

    private ControleurAccueil controleur;

    public VueAccueil() {
        setLayout(new BorderLayout());
        JPanel centre = new JPanel();
        centre.setOpaque(false);
        centre.setLayout(new BoxLayout(centre, BoxLayout.Y_AXIS));

        JLabel titre = Style.texte("Bienvenue", Font.BOLD, 34f, Style.TEXTE);
        titre.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sousTitre = Style.texte("Choisissez votre rôle pour continuer", Font.PLAIN, 16f, Style.GRIS);
        sousTitre.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton enqueteur = Style.primaire("Entrer comme enquêteur");
        enqueteur.addActionListener(e -> controleur.choisirEnqueteur());
        JButton participant = Style.primaireVert("Entrer comme participant");
        participant.addActionListener(e -> controleur.choisirParticipant());

        JPanel cartes = new JPanel(new GridLayout(1, 2, 24, 0));
        cartes.setOpaque(false);
        cartes.add(carteRole("✎", Style.BLEU, "Je suis enquêteur",
                "Je crée des questionnaires, j'organise leurs sections et leurs questions, "
                        + "je les ouvre, les clos ou les supprime, puis je consulte les résultats. "
                        + "Accès protégé par un code fourni par l'UT2J.", enqueteur));
        cartes.add(carteRole("☑", Style.VERT, "Je suis participant",
                "Je consulte les questionnaires ouverts, je réponds aux questions "
                        + "puis je soumets mes réponses.", participant));
        cartes.setMaximumSize(new Dimension(820, 320));
        cartes.setAlignmentX(Component.CENTER_ALIGNMENT);

        centre.add(titre);
        centre.add(Box.createVerticalStrut(8));
        centre.add(sousTitre);
        centre.add(Box.createVerticalStrut(36));
        centre.add(cartes);

        JPanel enveloppe = new JPanel(new GridBagLayout());
        enveloppe.setBackground(Style.FOND);
        enveloppe.add(centre);
        add(Style.ecran("Questionnaires UT2J", enveloppe), BorderLayout.CENTER);
    }

    private JPanel carteRole(String icone, java.awt.Color couleur, String titre, String texte, JButton bouton) {
        JPanel c = Style.carte();
        c.setLayout(new BorderLayout(0, 14));
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDURE, 1, true),
                BorderFactory.createEmptyBorder(28, 28, 28, 28)));
        JPanel haut = new JPanel();
        haut.setOpaque(false);
        haut.setLayout(new BoxLayout(haut, BoxLayout.Y_AXIS));
        haut.add(Style.texte(icone, Font.PLAIN, 30f, couleur));
        haut.add(Box.createVerticalStrut(12));
        haut.add(Style.texte(titre, Font.BOLD, 20f, Style.TEXTE));
        c.add(haut, BorderLayout.NORTH);
        c.add(Style.texte("<html><div style='width:300px'>" + texte + "</div></html>",
                Font.PLAIN, 14f, Style.GRIS), BorderLayout.CENTER);
        c.add(bouton, BorderLayout.SOUTH);
        return c;
    }

    public void setControleur(ControleurAccueil controleur) {
        this.controleur = controleur;
    }

    /** L'écran est statique : rien à rafraîchir. */
    public void afficher() {
        revalidate();
        repaint();
    }
}
