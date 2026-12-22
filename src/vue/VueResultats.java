package vue;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import controleur.ControleurResultats;
import modele.Resultats;
import modele.questionnaire.Proposition;
import modele.questionnaire.Question;
import modele.questionnaire.QuestionFermee;
import modele.questionnaire.QuestionOuverte;
import modele.questionnaire.Questionnaire;
import modele.questionnaire.Section;

/** Résultats d'un questionnaire : nombre de réponses, barres par proposition, réponses textuelles. */
public class VueResultats extends JPanel {

    private ControleurResultats controleur;
    private final JLabel titre = Style.texte(" ", Font.BOLD, 26f, Style.TEXTE);
    private final JPanel contenu = new JPanel();

    public VueResultats() {
        setLayout(new BorderLayout());
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(Style.FOND);
        page.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));

        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        entete.add(titre, BorderLayout.WEST);
        JButton retour = Style.lien("← Mes questionnaires", Style.BLEU);
        retour.addActionListener(e -> controleur.retour());
        entete.add(retour, BorderLayout.EAST);

        contenu.setOpaque(false);
        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
        JPanel conteneur = new JPanel(new BorderLayout());
        conteneur.setOpaque(false);
        conteneur.add(contenu, BorderLayout.NORTH);
        JScrollPane defil = new JScrollPane(conteneur);
        defil.setBorder(null);
        defil.getViewport().setBackground(Style.FOND);
        defil.getVerticalScrollBar().setUnitIncrement(16);

        page.add(entete, BorderLayout.NORTH);
        page.add(defil, BorderLayout.CENTER);
        add(Style.ecran("Questionnaires UT2J · Espace enquêteur · Résultats", page), BorderLayout.CENTER);
    }

    public void setControleur(ControleurResultats controleur) {
        this.controleur = controleur;
    }

    /** Affiche les résultats r du questionnaire q (q fournit la structure et les libellés). */
    public void afficherResultats(Questionnaire q, Resultats r) {
        titre.setText(q.getTitre());
        contenu.removeAll();

        JPanel total = Style.carte();
        total.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 0));
        total.add(Style.texte(String.valueOf(r.getNombreReponses()), Font.BOLD, 48f, Style.BLEU));
        total.add(Style.texte(r.getNombreReponses() > 1 ? "réponses reçues" : "réponse reçue",
                Font.PLAIN, 18f, Style.TEXTE));
        ajouterBloc(total);

        if (r.getNombreReponses() == 0) {
            JLabel vide = Style.texte("Aucune réponse pour le moment.", Font.BOLD, 16f, Style.GRIS);
            vide.setAlignmentX(Component.LEFT_ALIGNMENT);
            contenu.add(vide);
        } else {
            for (Style.Entree en : Style.aplatir(q.getRacine())) {
                if (en.element() instanceof Question k) {
                    ajouterBloc(carteQuestion(en, k, r));
                }
            }
        }
        contenu.revalidate();
        contenu.repaint();
    }

    private void ajouterBloc(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height + 40));
        contenu.add(c);
        contenu.add(Box.createVerticalStrut(14));
    }

    private JPanel carteQuestion(Style.Entree en, Question k, Resultats r) {
        JPanel carte = Style.carte();
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        Section s = en.parent();
        String contexte = !en.numero().isEmpty()
                ? Style.libelleSection(en.numero(), s) + " · " + k.getType() : k.getType();
        JLabel ctx = Style.texte(contexte, Font.PLAIN, 13f, Style.GRIS);
        JLabel intitule = Style.texte(k.getIntitule(), Font.BOLD, 17f, Style.TEXTE);
        ctx.setAlignmentX(Component.LEFT_ALIGNMENT);
        intitule.setAlignmentX(Component.LEFT_ALIGNMENT);
        carte.add(ctx);
        carte.add(intitule);
        carte.add(Box.createVerticalStrut(10));

        if (k instanceof QuestionFermee qf) {
            JPanel grille = new JPanel(new GridBagLayout());
            grille.setOpaque(false);
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(4, 0, 4, 12);
            c.anchor = GridBagConstraints.WEST;
            int max = Math.max(1, r.getNombreReponses());
            int ligne = 0;
            for (Proposition p : qf.getPropositions()) {
                int n = r.getSelections(p);
                c.gridy = ligne++;
                c.gridx = 0;
                c.weightx = 0;
                c.fill = GridBagConstraints.NONE;
                grille.add(Style.texte(p.getLibelle(), Font.PLAIN, 14f, Style.TEXTE), c);
                c.gridx = 1;
                c.weightx = 1;
                c.fill = GridBagConstraints.HORIZONTAL;
                grille.add(new Barre(n / (double) max), c);
                c.gridx = 2;
                c.weightx = 0;
                c.fill = GridBagConstraints.NONE;
                grille.add(Style.texte(String.valueOf(n), Font.BOLD, 14f, Style.TEXTE), c);
            }
            grille.setAlignmentX(Component.LEFT_ALIGNMENT);
            carte.add(grille);
        } else if (k instanceof QuestionOuverte) {
            List<String> textes = r.getTextes(k);
            if (textes.isEmpty()) {
                JLabel aucun = Style.texte("Aucune réponse textuelle.", Font.ITALIC, 14f, Style.GRIS);
                aucun.setAlignmentX(Component.LEFT_ALIGNMENT);
                carte.add(aucun);
            }
            for (String t : textes) {
                JLabel l = Style.texte("<html><div style='width:600px'>" + VueEnqueteur.echapper(t)
                        + "</div></html>", Font.PLAIN, 14f, Style.TEXTE);
                l.setOpaque(true);
                l.setBackground(Style.FOND);
                l.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
                l.setAlignmentX(Component.LEFT_ALIGNMENT);
                carte.add(l);
                carte.add(Box.createVerticalStrut(6));
            }
        }
        return carte;
    }

    /** Barre horizontale proportionnelle (graphique en barres). */
    private static final class Barre extends JComponent {
        private final double proportion;

        Barre(double proportion) {
            this.proportion = Math.max(0, Math.min(1, proportion));
            setPreferredSize(new Dimension(260, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int h = getHeight();
            g2.setColor(Style.BANDEAU);
            g2.fillRoundRect(0, 0, getWidth(), h, h, h);
            int w = (int) Math.round(getWidth() * proportion);
            if (w > 0) {
                g2.setColor(Style.BLEU);
                g2.fillRoundRect(0, 0, Math.max(w, h), h, h, h);
            }
            g2.dispose();
        }
    }
}
