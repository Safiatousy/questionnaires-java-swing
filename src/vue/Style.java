package vue;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.Border;

import modele.questionnaire.ElementQuestionnaire;
import modele.questionnaire.EtatQuestionnaire;
import modele.questionnaire.Section;

/** Couleurs, composants et numérotation communs aux vues (purement graphique). */
final class Style {

    static final Color FOND = new Color(0xF3F4F6);
    static final Color BANDEAU = new Color(0xE5E7EB);
    static final Color BLANC = Color.WHITE;
    static final Color BORDURE = new Color(0xD7DBE0);
    static final Color TEXTE = new Color(0x1F2430);
    static final Color GRIS = new Color(0x5B6270);
    static final Color BLEU = new Color(0x1F5FC1);
    static final Color BLEU_CLAIR = new Color(0xDCE7F8);
    static final Color VERT = new Color(0x0F6E56);
    static final Color VERT_CLAIR = new Color(0xD9F0E7);
    static final Color ROUGE = new Color(0xB42318);
    static final Color ROUGE_CLAIR = new Color(0xFDF0EF);
    static final Color JAUNE_CLAIR = new Color(0xF7E7BC);
    static final Color JAUNE = new Color(0x7A5A00);

    private Style() {
    }

    /** Agrandissement global du texte (1.0 = tailles d'origine). */
    static final float ECHELLE = 1.2f;

    private static final Font BASE = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

    /** Police à la taille demandée, multipliée par ECHELLE. */
    static Font police(int style, float taille) {
        return BASE.deriveFont(style, taille * ECHELLE);
    }

    static JLabel texte(String s, int style, float taille, Color couleur) {
        JLabel l = new JLabel(s);
        l.setFont(police(style, taille));
        l.setForeground(couleur);
        return l;
    }

    static JPanel bandeau(String chemin) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        p.setBackground(BANDEAU);
        p.add(texte(chemin, Font.PLAIN, 13f, GRIS));
        return p;
    }

    /** Panneau d'écran : bandeau en haut, contenu au centre. */
    static JPanel ecran(String chemin, JComponent contenu) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(FOND);
        p.add(bandeau(chemin), BorderLayout.NORTH);
        p.add(contenu, BorderLayout.CENTER);
        return p;
    }

    static Border bordureCarte(Color couleur) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(couleur, 1, true),
                BorderFactory.createEmptyBorder(16, 20, 16, 20));
    }

    static JPanel carte() {
        JPanel p = new JPanel();
        p.setBackground(BLANC);
        p.setBorder(bordureCarte(BORDURE));
        return p;
    }

    private static JButton bouton(String texte, Color fond, Color encre, Color bord) {
        JButton b = new JButton(texte);
        b.setFont(police(Font.BOLD, 13f));
        b.setBackground(fond);
        b.setForeground(encre);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bord, 1, true),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        return b;
    }

    static JButton primaire(String texte) {
        return bouton(texte, BLEU, BLANC, BLEU);
    }

    static JButton primaireVert(String texte) {
        return bouton(texte, VERT, BLANC, VERT);
    }

    static JButton secondaire(String texte) {
        return bouton(texte, BLANC, TEXTE, BORDURE);
    }

    static JButton danger(String texte) {
        return bouton(texte, BLANC, ROUGE, ROUGE);
    }

    static JButton dangerPlein(String texte) {
        return bouton(texte, ROUGE, BLANC, ROUGE);
    }

    static JButton lien(String texte, Color couleur) {
        JButton b = new JButton("<html><u>" + texte + "</u></html>");
        b.setFont(police(Font.PLAIN, 14f));
        b.setForeground(couleur);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static JLabel badge(String texte, Color fond, Color encre) {
        JLabel l = texte(texte, Font.BOLD, 12f, encre);
        l.setOpaque(true);
        l.setBackground(fond);
        l.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        return l;
    }

    static JLabel badgeEtat(EtatQuestionnaire etat) {
        return switch (etat) {
            case BROUILLON -> badge(etat.getLibelle(), JAUNE_CLAIR, JAUNE);
            case OUVERT -> badge(etat.getLibelle(), VERT_CLAIR, VERT);
            case CLOTURE -> badge(etat.getLibelle(), BANDEAU, GRIS);
        };
    }

    static Dimension largeurMax(int largeur, int hauteur) {
        return new Dimension(largeur, hauteur);
    }

    // ----- Numérotation des sections (1, 1.1, 2 ...) -----

    /** Un élément de l'arbre avec son numéro de section et sa section parente. */
    record Entree(String numero, ElementQuestionnaire element, int profondeur, Section parent) {
    }

    /** Parcours en profondeur de l'arbre ; les questions portent le numéro de leur section. */
    static List<Entree> aplatir(Section racine) {
        List<Entree> liste = new ArrayList<>();
        parcourir(racine, "", 0, liste);
        return liste;
    }

    private static void parcourir(Section section, String prefixe, int profondeur, List<Entree> liste) {
        int n = 0;
        for (ElementQuestionnaire e : section.getEnfants()) {
            if (e instanceof Section s) {
                n++;
                String numero = prefixe.isEmpty() ? String.valueOf(n) : prefixe + "." + n;
                liste.add(new Entree(numero, s, profondeur, section));
                parcourir(s, numero, profondeur + 1, liste);
            } else {
                liste.add(new Entree(prefixe, e, profondeur, section));
            }
        }
    }

    /** « 1. Titre » pour une section principale, « 1.1 Titre » pour une sous-section. */
    static String libelleSection(String numero, Section s) {
        if (numero == null || numero.isEmpty()) {
            return s.getTitre();
        }
        return numero + (numero.contains(".") ? " " : ". ") + s.getTitre();
    }

    static int compterSections(Section racine) {
        int n = 0;
        for (Entree e : aplatir(racine)) {
            if (e.element() instanceof Section) {
                n++;
            }
        }
        return n;
    }
}
