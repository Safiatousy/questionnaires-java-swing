package vue;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;

import controleur.ControleurParticipant;
import modele.SessionParticipant;
import modele.questionnaire.ElementQuestionnaire;
import modele.questionnaire.Proposition;
import modele.questionnaire.Question;
import modele.questionnaire.QuestionChoixUnique;
import modele.questionnaire.QuestionFermee;
import modele.questionnaire.Questionnaire;
import modele.questionnaire.Section;
import modele.reponse.Reponse;
import modele.reponse.ReponseChoix;
import modele.reponse.ReponseTexte;

/**
 * Espace participant. Trois écrans de la maquette dans un CardLayout :
 * liste des questionnaires, réponse (onglets par section) et confirmation.
 */
public class VueParticipant extends JPanel {

    private static final String LISTE = "liste";
    private static final String REPONSE = "reponse";
    private static final String CONFIRMATION = "confirmation";

    private ControleurParticipant controleur;
    private final CardLayout cartes = new CardLayout();

    // Liste
    private final JPanel listeCartes = new JPanel();
    private final JLabel messageListe = Style.texte(" ", Font.PLAIN, 14f, Style.ROUGE);

    // Réponse
    private Questionnaire courant;
    private final JLabel titreQuestionnaire = Style.texte(" ", Font.BOLD, 26f, Style.TEXTE);
    private final JLabel descriptionQuestionnaire = Style.texte(" ", Font.PLAIN, 14f, Style.GRIS);
    private final JTabbedPane onglets = new JTabbedPane();
    private final JLabel erreurs = Style.texte(" ", Font.PLAIN, 13f, Style.ROUGE);
    private final JButton sectionSuivante = Style.secondaire("Section suivante →");
    private final Map<Question, Supplier<Reponse>> saisies = new LinkedHashMap<>();
    private final Map<Question, Integer> ongletDeQuestion = new LinkedHashMap<>();

    // Confirmation
    private final JLabel texteConfirmation = Style.texte(" ", Font.PLAIN, 15f, Style.GRIS);

    public VueParticipant() {
        setLayout(cartes);
        add(Style.ecran("Questionnaires UT2J · Espace participant", construireListe()), LISTE);
        add(Style.ecran("Questionnaires UT2J · Espace participant · Réponse", construireReponse()), REPONSE);
        add(Style.ecran("Questionnaires UT2J · Espace participant · Confirmation", construireConfirmation()),
                CONFIRMATION);
    }

    public void setControleur(ControleurParticipant controleur) {
        this.controleur = controleur;
    }

    // =====================================================================
    // Liste
    // =====================================================================

    private JPanel construireListe() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setBackground(Style.FOND);
        page.setBorder(BorderFactory.createEmptyBorder(28, 40, 28, 40));

        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        JPanel gauche = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        gauche.setOpaque(false);
        gauche.add(Style.texte("Questionnaires", Font.BOLD, 28f, Style.TEXTE));
        gauche.add(Style.badge("Participant", Style.VERT_CLAIR, Style.VERT));
        JButton accueil = Style.lien("Retour à l'accueil", Style.VERT);
        accueil.addActionListener(e -> controleur.retourAccueil());
        entete.add(gauche, BorderLayout.WEST);
        entete.add(accueil, BorderLayout.EAST);

        JPanel haut = new JPanel();
        haut.setOpaque(false);
        haut.setLayout(new BoxLayout(haut, BoxLayout.Y_AXIS));
        entete.setAlignmentX(Component.LEFT_ALIGNMENT);
        haut.add(entete);
        haut.add(Box.createVerticalStrut(12));
        JLabel info = Style.texte("<html>Vous pouvez répondre une fois à chaque questionnaire ouvert. "
                + "Les questionnaires clos (en rouge) ne sont plus accessibles.</html>", Font.PLAIN, 14f, Style.GRIS);
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        haut.add(info);
        messageListe.setAlignmentX(Component.LEFT_ALIGNMENT);
        haut.add(messageListe);

        listeCartes.setOpaque(false);
        listeCartes.setLayout(new BoxLayout(listeCartes, BoxLayout.Y_AXIS));
        JPanel conteneur = new JPanel(new BorderLayout());
        conteneur.setOpaque(false);
        conteneur.add(listeCartes, BorderLayout.NORTH);
        JScrollPane defil = new JScrollPane(conteneur);
        defil.setBorder(null);
        defil.getViewport().setBackground(Style.FOND);
        defil.getVerticalScrollBar().setUnitIncrement(16);

        page.add(haut, BorderLayout.NORTH);
        page.add(defil, BorderLayout.CENTER);
        return page;
    }

    private JPanel carteQuestionnaire(Questionnaire q, boolean dejaRepondu) {
        boolean ouvert = q.estOuvert();
        JPanel carte = new JPanel(new BorderLayout(16, 0));
        carte.setBackground(ouvert ? Style.BLANC : Style.ROUGE_CLAIR);
        carte.setBorder(Style.bordureCarte(ouvert ? Style.BORDURE : Style.ROUGE));
        carte.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        carte.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel textes = new JPanel();
        textes.setOpaque(false);
        textes.setLayout(new BoxLayout(textes, BoxLayout.Y_AXIS));
        JPanel ligneTitre = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        ligneTitre.setOpaque(false);
        ligneTitre.add(Style.texte(q.getTitre(), Font.BOLD, 18f, ouvert ? Style.TEXTE : Style.ROUGE));
        ligneTitre.add(ouvert ? Style.badgeEtat(q.getEtat()) : Style.badge("Clos", new java.awt.Color(0xF8D7D4), Style.ROUGE));
        ligneTitre.setAlignmentX(Component.LEFT_ALIGNMENT);
        textes.add(ligneTitre);
        String description = ouvert ? q.getDescription()
                : "Ce questionnaire est clos : il n'accepte plus de réponses.";
        JLabel desc = Style.texte(description.isEmpty() ? " " : description, Font.PLAIN, 14f,
                ouvert ? Style.GRIS : Style.ROUGE);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        textes.add(Box.createVerticalStrut(4));
        textes.add(desc);
        int nq = q.getRacine().compterQuestions();
        int ns = Style.compterSections(q.getRacine());
        JLabel compte = Style.texte(nq + " question" + (nq > 1 ? "s" : "") + " · " + ns + " section"
                + (ns > 1 ? "s" : ""), Font.PLAIN, 13f, ouvert ? Style.GRIS : Style.ROUGE);
        compte.setAlignmentX(Component.LEFT_ALIGNMENT);
        textes.add(Box.createVerticalStrut(4));
        textes.add(compte);
        carte.add(textes, BorderLayout.CENTER);

        JButton bouton;
        if (ouvert && dejaRepondu) {
            bouton = Style.secondaire("✓ Déjà répondu");
            bouton.setEnabled(false);
            bouton.setToolTipText("Vous avez déjà répondu à ce questionnaire.");
        } else if (ouvert) {
            bouton = Style.primaireVert("Répondre");
            bouton.addActionListener(e -> controleur.demanderQuestionnaire(q));
        } else {
            bouton = Style.secondaire("Clôturé");
            bouton.setEnabled(false);
        }
        JPanel droite = new JPanel(new GridBagLayout());
        droite.setOpaque(false);
        droite.add(bouton);
        carte.add(droite, BorderLayout.EAST);
        return carte;
    }

    public void afficherListe(List<Questionnaire> liste) {
        afficherListe(liste, null);
    }

    /** Liste des questionnaires ; ceux auxquels la session a déjà répondu ne sont plus accessibles. */
    public void afficherListe(List<Questionnaire> liste, SessionParticipant session) {
        messageListe.setText(" ");
        listeCartes.removeAll();
        if (liste.isEmpty()) {
            JLabel vide = Style.texte("Aucun questionnaire disponible", Font.BOLD, 16f, Style.GRIS);
            vide.setAlignmentX(Component.LEFT_ALIGNMENT);
            listeCartes.add(Box.createVerticalStrut(20));
            listeCartes.add(vide);
        }
        for (Questionnaire q : liste) {
            listeCartes.add(carteQuestionnaire(q, session != null && session.aRepondu(q)));
            listeCartes.add(Box.createVerticalStrut(14));
        }
        listeCartes.revalidate();
        listeCartes.repaint();
        cartes.show(this, LISTE);
    }

    /** Le questionnaire demandé n'accepte pas de réponses. */
    public void afficherMessageRefus() {
        afficherMessageRefus("Ce questionnaire est clos : il n'accepte plus de réponses.");
    }

    /** Refus avec le message du modèle (questionnaire clos, ou déjà répondu). */
    public void afficherMessageRefus(String message) {
        messageListe.setText(message);
        cartes.show(this, LISTE);
    }

    public String getMessageListe() {
        return messageListe.getText().isBlank() ? "" : messageListe.getText();
    }

    // =====================================================================
    // Réponse
    // =====================================================================

    private JPanel construireReponse() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBackground(Style.FOND);
        page.setBorder(BorderFactory.createEmptyBorder(22, 40, 22, 40));

        JPanel haut = new JPanel();
        haut.setOpaque(false);
        haut.setLayout(new BoxLayout(haut, BoxLayout.Y_AXIS));
        haut.add(titreQuestionnaire);
        haut.add(Box.createVerticalStrut(4));
        haut.add(descriptionQuestionnaire);
        haut.add(Box.createVerticalStrut(6));
        haut.add(erreurs);

        onglets.setFont(Style.police(Font.BOLD, 14f));
        onglets.addChangeListener(e -> majBoutonSuivant());

        JPanel bas = new JPanel(new BorderLayout());
        bas.setOpaque(false);
        JButton quitter = Style.lien("← Quitter", Style.VERT);
        quitter.addActionListener(e -> controleur.quitter());
        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        droite.setOpaque(false);
        sectionSuivante.addActionListener(e -> {
            int i = onglets.getSelectedIndex();
            if (i < onglets.getTabCount() - 1) {
                onglets.setSelectedIndex(i + 1);
            }
        });
        JButton soumettre = Style.primaireVert("Soumettre mes réponses");
        soumettre.addActionListener(e -> soumettre());
        droite.add(sectionSuivante);
        droite.add(soumettre);
        bas.add(quitter, BorderLayout.WEST);
        bas.add(droite, BorderLayout.EAST);

        page.add(haut, BorderLayout.NORTH);
        page.add(onglets, BorderLayout.CENTER);
        page.add(bas, BorderLayout.SOUTH);
        return page;
    }

    private void majBoutonSuivant() {
        sectionSuivante.setEnabled(onglets.getSelectedIndex() < onglets.getTabCount() - 1);
    }

    /** Transmet chaque réponse saisie au contrôleur, puis demande la soumission. */
    private void soumettre() {
        for (Map.Entry<Question, Supplier<Reponse>> e : saisies.entrySet()) {
            controleur.enregistrerReponse(e.getKey(), e.getValue().get());
        }
        controleur.soumettre();
    }

    public void afficherQuestionnaire(Questionnaire q) {
        courant = q;
        saisies.clear();
        ongletDeQuestion.clear();
        onglets.removeAll();
        erreurs.setText(" ");
        titreQuestionnaire.setText(q.getTitre());
        descriptionQuestionnaire.setText(q.getDescription().isEmpty() ? " " : q.getDescription());

        // Questions placées directement à la racine : onglet « Général »
        List<ElementQuestionnaire> horsSection = new ArrayList<>();
        for (ElementQuestionnaire e : q.getRacine().getEnfants()) {
            if (e instanceof Question) {
                horsSection.add(e);
            }
        }
        if (!horsSection.isEmpty()) {
            JPanel contenu = nouveauContenu();
            for (ElementQuestionnaire e : horsSection) {
                ajouterQuestion(contenu, (Question) e, 0);
            }
            ajouterOnglet("Général", contenu);
        }
        int n = 0;
        for (ElementQuestionnaire e : q.getRacine().getEnfants()) {
            if (e instanceof Section s) {
                n++;
                JPanel contenu = nouveauContenu();
                int index = onglets.getTabCount();
                remplirSection(contenu, s, String.valueOf(n), index, true);
                ajouterOnglet(Style.libelleSection(String.valueOf(n), s), contenu);
            }
        }
        if (onglets.getTabCount() > 0) {
            onglets.setSelectedIndex(0);
        }
        majBoutonSuivant();
        cartes.show(this, REPONSE);
    }

    private JPanel nouveauContenu() {
        JPanel p = new JPanel();
        p.setBackground(Style.BLANC);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));
        return p;
    }

    private void ajouterOnglet(String titre, JPanel contenu) {
        JPanel enveloppe = new JPanel(new BorderLayout());
        enveloppe.setBackground(Style.BLANC);
        enveloppe.add(contenu, BorderLayout.NORTH);
        JScrollPane defil = new JScrollPane(enveloppe);
        defil.setBorder(BorderFactory.createLineBorder(Style.BORDURE));
        defil.getVerticalScrollBar().setUnitIncrement(16);
        onglets.addTab(titre, defil);
    }

    private void remplirSection(JPanel contenu, Section s, String numero, int indexOnglet, boolean principale) {
        if (!principale) {
            contenu.add(Box.createVerticalStrut(8));
            JSeparator sep = new JSeparator();
            sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            sep.setAlignmentX(Component.LEFT_ALIGNMENT);
            contenu.add(sep);
            contenu.add(Box.createVerticalStrut(10));
            JLabel titre = Style.texte(Style.libelleSection(numero, s), Font.BOLD, 17f, Style.VERT);
            titre.setAlignmentX(Component.LEFT_ALIGNMENT);
            contenu.add(titre);
            contenu.add(Box.createVerticalStrut(6));
        }
        int n = 0;
        for (ElementQuestionnaire e : s.getEnfants()) {
            if (e instanceof Question k) {
                ajouterQuestion(contenu, k, indexOnglet);
            } else if (e instanceof Section sous) {
                n++;
                remplirSection(contenu, sous, numero + "." + n, indexOnglet, false);
            }
        }
    }

    private void ajouterQuestion(JPanel contenu, Question k, int indexOnglet) {
        ongletDeQuestion.put(k, indexOnglet);
        JLabel intitule = Style.texte("<html>" + VueEnqueteur.echapper(k.getIntitule())
                + (k.estObligatoire() ? " <font color='#B42318'>*</font>" : "") + "</html>",
                Font.BOLD, 15f, Style.TEXTE);
        intitule.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenu.add(Box.createVerticalStrut(10));
        contenu.add(intitule);
        contenu.add(Box.createVerticalStrut(6));

        JComponent saisie;
        if (k instanceof QuestionFermee qf) {
            JPanel ligne = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            ligne.setOpaque(false);
            boolean unique = qf instanceof QuestionChoixUnique;
            ButtonGroup groupe = new ButtonGroup();
            Map<Proposition, javax.swing.AbstractButton> boutons = new LinkedHashMap<>();
            for (Proposition p : qf.getPropositions()) {
                javax.swing.AbstractButton b = unique ? new JRadioButton(p.getLibelle()) : new JCheckBox(p.getLibelle());
                b.setOpaque(false);
                b.setFont(Style.police(Font.PLAIN, 14f));
                b.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 18));
                if (unique) {
                    groupe.add(b);
                }
                boutons.put(p, b);
                ligne.add(b);
            }
            saisies.put(k, () -> {
                List<Proposition> selection = new ArrayList<>();
                boutons.forEach((p, b) -> {
                    if (b.isSelected()) {
                        selection.add(p);
                    }
                });
                return new ReponseChoix(selection);
            });
            saisie = ligne;
        } else {
            JTextArea zone = new JTextArea(3, 40);
            zone.setLineWrap(true);
            zone.setWrapStyleWord(true);
            zone.setFont(Style.police(Font.PLAIN, 14f));
            JScrollPane defil = new JScrollPane(zone);
            defil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
            saisies.put(k, () -> new ReponseTexte(zone.getText()));
            saisie = defil;
        }
        saisie.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenu.add(saisie);
        contenu.add(Box.createVerticalStrut(8));
    }

    /** Soumission refusée : liste des erreurs, et affichage de la section de la première question en défaut. */
    public void afficherErreurs(List<String> liste) {
        StringBuilder sb = new StringBuilder("<html><b>Soumission refusée :</b>");
        for (String e : liste) {
            sb.append("<br>• ").append(VueEnqueteur.echapper(e));
        }
        erreurs.setText(sb.append("</html>").toString());
        if (!liste.isEmpty()) {
            for (Map.Entry<Question, Integer> e : ongletDeQuestion.entrySet()) {
                if (liste.get(0).contains("« " + e.getKey().getIntitule() + " »")
                        && e.getValue() < onglets.getTabCount()) {
                    onglets.setSelectedIndex(e.getValue());
                    break;
                }
            }
        }
    }

    public String getMessageErreurs() {
        return erreurs.getText().isBlank() ? "" : erreurs.getText();
    }

    // =====================================================================
    // Confirmation
    // =====================================================================

    private JPanel construireConfirmation() {
        JPanel carte = Style.carte();
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BORDURE, 1, true),
                BorderFactory.createEmptyBorder(36, 48, 36, 48)));
        JLabel icone = Style.texte("✔", Font.BOLD, 42f, Style.VERT);
        JLabel titre = Style.texte("Merci pour votre participation !", Font.BOLD, 26f, Style.TEXTE);
        JButton retour = Style.primaireVert("Retour à la liste des questionnaires");
        retour.addActionListener(e -> controleur.afficherListe());
        for (JComponent c : new JComponent[]{icone, titre, texteConfirmation, retour}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        carte.add(icone);
        carte.add(Box.createVerticalStrut(14));
        carte.add(titre);
        carte.add(Box.createVerticalStrut(12));
        carte.add(texteConfirmation);
        carte.add(Box.createVerticalStrut(24));
        carte.add(retour);
        JPanel enveloppe = new JPanel(new GridBagLayout());
        enveloppe.setBackground(Style.FOND);
        enveloppe.add(carte);
        return enveloppe;
    }

    public void afficherConfirmation() {
        String titre = courant == null ? "" : VueEnqueteur.echapper(courant.getTitre());
        texteConfirmation.setText("<html><div style='text-align:center;width:380px'>Vos réponses au "
                + "questionnaire « " + titre + " » ont bien été enregistrées.</div></html>");
        cartes.show(this, CONFIRMATION);
    }
}
