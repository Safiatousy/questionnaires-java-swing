package vue;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.util.Arrays;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

import controleur.ControleurConnexion;

/** Écran de saisie du code d'accès enquêteur (champ masqué). */
public class VueConnexion extends JPanel {

    private ControleurConnexion controleur;
    private final JPasswordField champCode = new JPasswordField();
    private final JLabel erreur = Style.texte(" ", Font.PLAIN, 13f, Style.ROUGE);
    private final javax.swing.JToggleButton oeil = new javax.swing.JToggleButton();
    private final char caractereMasque;
    private final JPanel cadreCode;

    public VueConnexion() {
        setLayout(new BorderLayout());
        JPanel carte = Style.carte();
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDURE, 1, true),
                BorderFactory.createEmptyBorder(32, 40, 28, 40)));

        JLabel cadenas = Style.texte("🔒", Font.PLAIN, 30f, Style.BLEU);
        JLabel titre = Style.texte("Accès enquêteur", Font.BOLD, 26f, Style.TEXTE);
        JLabel texte = Style.texte("<html><div style='text-align:center;width:330px'>Saisissez le code "
                + "d'accès fourni par l'UT2J pour gérer vos questionnaires.</div></html>",
                Font.PLAIN, 14f, Style.GRIS);
        JLabel libelle = Style.texte("Code d'accès", Font.BOLD, 13f, Style.GRIS);

        champCode.setFont(Style.police(Font.PLAIN, 16f));
        champCode.setToolTipText("Saisir le code");
        champCode.addActionListener(e -> valider());
        caractereMasque = champCode.getEchoChar();

        // Bouton « œil » : afficher / masquer le code saisi
        oeil.setIcon(new IconeOeil(false));
        oeil.setSelectedIcon(new IconeOeil(true));
        oeil.setToolTipText("Afficher le code");
        oeil.setFocusPainted(false);
        oeil.setContentAreaFilled(false);
        oeil.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        oeil.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        oeil.getAccessibleContext().setAccessibleName("Afficher ou masquer le code");
        oeil.addActionListener(e -> basculerVisibilite());

        JPanel ligneCode = new JPanel(new BorderLayout());
        ligneCode.setBackground(Style.BLANC);
        ligneCode.add(champCode, BorderLayout.CENTER);
        ligneCode.add(oeil, BorderLayout.EAST);
        ligneCode.setMaximumSize(new Dimension(460, 50));
        ligneCode.setPreferredSize(new Dimension(460, 50));
        cadreCode = ligneCode;
        cadreCode.setBorder(BorderFactory.createLineBorder(Style.BLEU, 2, true));
        champCode.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        JButton valider = Style.primaire("Valider");
        valider.setMaximumSize(new Dimension(460, 50));
        valider.addActionListener(e -> valider());
        JButton retour = Style.lien("← Retour à l'accueil", Style.BLEU);
        retour.addActionListener(e -> controleur.retourAccueil());

        for (Component c : new Component[]{cadenas, titre, texte, retour}) {
            ((javax.swing.JComponent) c).setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        JPanel champ = new JPanel();
        champ.setOpaque(false);
        champ.setLayout(new BoxLayout(champ, BoxLayout.Y_AXIS));
        champ.setAlignmentX(Component.CENTER_ALIGNMENT);
        champ.setMaximumSize(new Dimension(460, 220));
        for (javax.swing.JComponent c : new javax.swing.JComponent[]{libelle, ligneCode, erreur, valider}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        champ.add(libelle);
        champ.add(Box.createVerticalStrut(6));
        champ.add(ligneCode);
        champ.add(Box.createVerticalStrut(6));
        champ.add(erreur);
        champ.add(Box.createVerticalStrut(10));
        champ.add(valider);

        carte.add(cadenas);
        carte.add(Box.createVerticalStrut(10));
        carte.add(titre);
        carte.add(Box.createVerticalStrut(10));
        carte.add(texte);
        carte.add(Box.createVerticalStrut(22));
        carte.add(champ);
        carte.add(Box.createVerticalStrut(14));
        carte.add(retour);

        JPanel enveloppe = new JPanel(new GridBagLayout());
        enveloppe.setBackground(Style.FOND);
        enveloppe.add(carte);
        add(Style.ecran("Questionnaires UT2J · Espace enquêteur · Accès", enveloppe), BorderLayout.CENTER);
    }

    private void valider() {
        controleur.valider(getCodeSaisi());
    }

    private void basculerVisibilite() {
        boolean visible = oeil.isSelected();
        champCode.setEchoChar(visible ? (char) 0 : caractereMasque);
        oeil.setToolTipText(visible ? "Masquer le code" : "Afficher le code");
        champCode.requestFocusInWindow();
    }

    /** Vrai si le code est actuellement affiché en clair à l'écran. */
    public boolean estCodeVisible() {
        return oeil.isSelected();
    }

    /** Icône d'œil dessinée (barrée quand le code est masqué). */
    private static final class IconeOeil implements javax.swing.Icon {
        private final boolean ouvert;

        IconeOeil(boolean ouvert) {
            this.ouvert = ouvert;
        }

        @Override
        public void paintIcon(Component c, java.awt.Graphics g, int x, int y) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new java.awt.BasicStroke(2f));
            g2.setColor(ouvert ? Style.BLEU : Style.GRIS);
            g2.translate(x, y);
            g2.draw(new java.awt.geom.Ellipse2D.Float(1, 5, 24, 14));
            g2.fill(new java.awt.geom.Ellipse2D.Float(9, 8, 8, 8));
            if (!ouvert) {
                g2.drawLine(3, 22, 23, 2);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 26;
        }

        @Override
        public int getIconHeight() {
            return 24;
        }
    }

    public void setControleur(ControleurConnexion controleur) {
        this.controleur = controleur;
    }

    /** Code saisi ; le tableau de caractères du champ est effacé après lecture. */
    public String getCodeSaisi() {
        char[] saisie = champCode.getPassword();
        String code = new String(saisie);
        Arrays.fill(saisie, '\0');
        return code;
    }

    public void afficherErreur(String message) {
        erreur.setText(message);
        cadreCode.setBorder(BorderFactory.createLineBorder(Style.ROUGE, 2, true));
        champCode.selectAll();
        champCode.requestFocusInWindow();
    }

    public String getMessageErreur() {
        return erreur.getText().isBlank() ? "" : erreur.getText();
    }

    /** Vide le champ et l'erreur : le code est redemandé à chaque entrée dans l'espace enquêteur. */
    public void reinitialiser() {
        champCode.setText("");
        erreur.setText(" ");
        cadreCode.setBorder(BorderFactory.createLineBorder(Style.BLEU, 2, true));
        // Le code est toujours masqué à l'arrivée sur l'écran
        oeil.setSelected(false);
        champCode.setEchoChar(caractereMasque);
        oeil.setToolTipText("Afficher le code");
        champCode.requestFocusInWindow();
    }
}
