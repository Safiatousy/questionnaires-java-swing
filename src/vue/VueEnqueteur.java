package vue;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;

import controleur.ControleurEnqueteur;
import modele.questionnaire.ElementQuestionnaire;
import modele.questionnaire.EtatQuestionnaire;
import modele.questionnaire.Question;
import modele.questionnaire.QuestionFermee;
import modele.questionnaire.Questionnaire;
import modele.questionnaire.Section;

/**
 * Espace enquêteur. Deux écrans de la maquette dans un CardLayout :
 * « Mes questionnaires » (liste) et l'éditeur d'un brouillon.
 * La confirmation de suppression est une boîte de dialogue.
 */
public class VueEnqueteur extends JPanel {

    private static final String LISTE = "liste";
    private static final String EDITEUR = "editeur";

    private ControleurEnqueteur controleur;
    private final CardLayout cartes = new CardLayout();

    // ----- Liste -----
    private final JPanel lignes = new JPanel(new GridBagLayout());
    private final JLabel erreurListe = Style.texte(" ", Font.PLAIN, 13f, Style.ROUGE);

    // ----- Éditeur -----
    private Questionnaire courant;
    private final JTextField champTitre = new JTextField();
    private final JTextField champDescription = new JTextField();
    private final JPanel zoneBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final DefaultMutableTreeNode noeudRacine = new DefaultMutableTreeNode();
    private final DefaultTreeModel modeleArbre = new DefaultTreeModel(noeudRacine);
    private final JTree arbre = new JTree(modeleArbre);
    private final JLabel detailSelection = Style.texte(" ", Font.PLAIN, 13f, Style.GRIS);
    private final JTextField champIntitule = new JTextField();
    private final JComboBox<String> choixType = new JComboBox<>(
            new String[]{Question.CHOIX_UNIQUE, Question.CHOIX_MULTIPLE, Question.OUVERTE});
    private final JCheckBox caseObligatoire = new JCheckBox("Obligatoire");
    private final JTextArea champPropositions = new JTextArea(4, 20);
    private final JLabel cibleQuestion = Style.texte(" ", Font.PLAIN, 12f, Style.GRIS);
    private final JLabel erreurEditeur = Style.texte(" ", Font.PLAIN, 13f, Style.ROUGE);

    public VueEnqueteur() {
        setLayout(cartes);
        add(Style.ecran("Questionnaires UT2J · Espace enquêteur", construireListe()), LISTE);
        add(Style.ecran("Questionnaires UT2J · Espace enquêteur · Éditeur", construireEditeur()), EDITEUR);
    }

    public void setControleur(ControleurEnqueteur controleur) {
        this.controleur = controleur;
    }

    // =====================================================================
    // Liste « Mes questionnaires »
    // =====================================================================

    private JPanel construireListe() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(Style.FOND);
        page.setBorder(BorderFactory.createEmptyBorder(28, 40, 28, 40));

        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        JPanel gauche = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        gauche.setOpaque(false);
        gauche.add(Style.texte("Mes questionnaires", Font.BOLD, 28f, Style.TEXTE));
        gauche.add(Style.badge("Enquêteur", Style.BLEU_CLAIR, Style.BLEU));
        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        droite.setOpaque(false);
        JButton deconnexion = Style.lien("Se déconnecter", Style.BLEU);
        deconnexion.addActionListener(e -> confirmerDeconnexion());
        JButton nouveau = Style.primaire("+ Nouveau questionnaire");
        nouveau.addActionListener(e -> demanderNouveauQuestionnaire());
        droite.add(deconnexion);
        droite.add(nouveau);
        entete.add(gauche, BorderLayout.WEST);
        entete.add(droite, BorderLayout.EAST);

        JPanel haut = new JPanel(new BorderLayout());
        haut.setOpaque(false);
        haut.add(entete, BorderLayout.NORTH);
        haut.add(erreurListe, BorderLayout.SOUTH);

        JPanel tableau = new JPanel(new BorderLayout());
        tableau.setBackground(Style.BLANC);
        tableau.setBorder(BorderFactory.createLineBorder(Style.BORDURE, 1, true));
        lignes.setBackground(Style.BLANC);
        JPanel conteneurLignes = new JPanel(new BorderLayout());
        conteneurLignes.setBackground(Style.BLANC);
        conteneurLignes.add(lignes, BorderLayout.NORTH);
        JScrollPane defilement = new JScrollPane(conteneurLignes);
        defilement.setBorder(null);
        defilement.getVerticalScrollBar().setUnitIncrement(16);
        tableau.add(defilement, BorderLayout.CENTER);

        page.add(haut, BorderLayout.NORTH);
        page.add(tableau, BorderLayout.CENTER);
        return page;
    }

    private void demanderNouveauQuestionnaire() {
        JTextField titre = new JTextField(28);
        JTextField description = new JTextField(28);
        JPanel formulaire = new JPanel(new GridLayout(0, 1, 4, 4));
        formulaire.add(new JLabel("Titre du questionnaire"));
        formulaire.add(titre);
        formulaire.add(new JLabel("Description"));
        formulaire.add(description);
        int choix = JOptionPane.showConfirmDialog(this, formulaire, "Nouveau questionnaire",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choix == JOptionPane.OK_OPTION) {
            controleur.creerQuestionnaire(titre.getText(), description.getText());
        }
    }

    private void confirmerSuppression(Questionnaire q) {
        int n = q.nombreReponses();
        String message = "<html><div style='width:340px'><b>Supprimer ce questionnaire ?</b><br><br>« "
                + echapper(q.getTitre()) + " » et ses <b>" + n + " réponse" + (n > 1 ? "s" : "")
                + "</b> seront supprimés.<br><br><font color='#B42318'>Cette action est définitive.</font>"
                + "</div></html>";
        Object[] options = {"Supprimer définitivement", "Annuler"};
        int choix = JOptionPane.showOptionDialog(this, message, "Supprimer ce questionnaire ?",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[1]);
        if (choix == 0) {
            controleur.supprimer(q);
        }
    }

    private void confirmerDeconnexion() {
        String message = "<html><div style='width:340px'><b>Se déconnecter ?</b><br><br>"
                + "Vous allez quitter l'espace enquêteur. Le code d'accès vous sera redemandé "
                + "pour y revenir.</div></html>";
        Object[] options = {"Se déconnecter", "Annuler"};
        int choix = JOptionPane.showOptionDialog(this, message, "Se déconnecter ?",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[1]);
        if (choix == 0) {
            controleur.seDeconnecter();
        }
    }

    public void afficherQuestionnaires(List<Questionnaire> liste) {
        erreurListe.setText(" ");
        lignes.removeAll();
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(14, 20, 14, 20);

        ajouterCellule(Style.texte("TITRE", Font.BOLD, 12f, Style.GRIS), c, 0, 1.0);
        ajouterCellule(Style.texte("ÉTAT", Font.BOLD, 12f, Style.GRIS), c, 1, 0);
        ajouterCellule(Style.texte("RÉPONSES", Font.BOLD, 12f, Style.GRIS), c, 2, 0);
        ajouterCellule(Style.texte("ACTIONS", Font.BOLD, 12f, Style.GRIS), c, 3, 0);

        if (liste.isEmpty()) {
            c.gridy = 1;
            c.gridx = 0;
            c.gridwidth = 4;
            lignes.add(Style.texte("Aucun questionnaire. Cliquez sur « + Nouveau questionnaire ».",
                    Font.PLAIN, 14f, Style.GRIS), c);
            c.gridwidth = 1;
        }
        int ligne = 1;
        for (Questionnaire q : liste) {
            c.gridy = ligne++;
            ajouterCellule(Style.texte("<html><div style='width:300px'>" + echapper(q.getTitre())
                    + "</div></html>", Font.BOLD, 15f, Style.TEXTE), c, 0, 1.0);
            ajouterCellule(Style.badgeEtat(q.getEtat()), c, 1, 0);
            ajouterCellule(Style.texte(String.valueOf(q.nombreReponses()), Font.PLAIN, 15f, Style.TEXTE), c, 2, 0);
            ajouterCellule(actions(q), c, 3, 0);
        }
        lignes.revalidate();
        lignes.repaint();
        cartes.show(this, LISTE);
    }

    private void ajouterCellule(Component comp, GridBagConstraints c, int x, double poids) {
        c.gridx = x;
        c.weightx = poids;
        lignes.add(comp, c);
    }

    private JPanel actions(Questionnaire q) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        if (q.getEtat() == EtatQuestionnaire.BROUILLON) {
            JButton modifier = Style.secondaire("Modifier");
            modifier.addActionListener(e -> controleur.modifier(q));
            JButton ouvrir = Style.primaire("Ouvrir");
            ouvrir.addActionListener(e -> controleur.ouvrir(q));
            p.add(modifier);
            p.add(ouvrir);
        } else {
            JButton resultats = Style.primaire("Résultats");
            resultats.addActionListener(e -> controleur.consulterResultats(q));
            p.add(resultats);
            if (q.getEtat() == EtatQuestionnaire.OUVERT) {
                JButton clore = Style.secondaire("Clore");
                clore.addActionListener(e -> controleur.clore(q));
                p.add(clore);
            } else {
                JButton rouvrir = Style.secondaire("Rouvrir");
                rouvrir.addActionListener(e -> controleur.rouvrir(q));
                p.add(rouvrir);
            }
        }
        JButton supprimer = Style.danger("Supprimer");
        supprimer.addActionListener(e -> confirmerSuppression(q));
        p.add(supprimer);
        return p;
    }

    // =====================================================================
    // Éditeur
    // =====================================================================

    private JPanel construireEditeur() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setBackground(Style.FOND);
        page.setBorder(BorderFactory.createEmptyBorder(18, 32, 18, 32));

        // --- En-tête : titre, description, état ---
        JPanel entete = new JPanel(new GridBagLayout());
        entete.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 0, 2, 16);
        c.anchor = GridBagConstraints.WEST;
        c.gridy = 0;
        c.gridx = 0;
        entete.add(Style.texte("Titre du questionnaire", Font.BOLD, 13f, Style.GRIS), c);
        c.gridx = 1;
        entete.add(Style.texte("Description", Font.BOLD, 13f, Style.GRIS), c);
        c.gridy = 1;
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 0.4;
        champTitre.setFont(Style.police(Font.PLAIN, 15f));
        champTitre.setPreferredSize(new Dimension(300, 36));
        entete.add(champTitre, c);
        c.gridx = 1;
        c.weightx = 0.6;
        champDescription.setFont(Style.police(Font.PLAIN, 15f));
        champDescription.setPreferredSize(new Dimension(400, 36));
        entete.add(champDescription, c);
        c.gridx = 2;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        zoneBadge.setOpaque(false);
        entete.add(zoneBadge, c);

        // --- Centre : structure | élément sélectionné + nouvelle question ---
        JPanel centre = new JPanel(new GridLayout(1, 2, 18, 0));
        centre.setOpaque(false);
        centre.add(construireStructure());
        centre.add(construireFormulaire());

        // --- Bas : actions ---
        JPanel bas = new JPanel(new BorderLayout());
        bas.setOpaque(false);
        JButton retour = Style.lien("← Retour à mes questionnaires", Style.BLEU);
        retour.addActionListener(e -> controleur.afficherListe());
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        JButton supprimer = Style.danger("Supprimer le questionnaire");
        supprimer.addActionListener(e -> {
            if (courant != null) {
                confirmerSuppression(courant);
            }
        });
        JButton enregistrer = Style.secondaire("Enregistrer le brouillon");
        enregistrer.addActionListener(e ->
                controleur.enregistrerBrouillon(champTitre.getText(), champDescription.getText()));
        JButton ouvrir = Style.primaire("Ouvrir aux réponses");
        ouvrir.addActionListener(e ->
                controleur.ouvrirDepuisEditeur(champTitre.getText(), champDescription.getText()));
        boutons.add(supprimer);
        boutons.add(enregistrer);
        boutons.add(ouvrir);
        bas.add(retour, BorderLayout.WEST);
        bas.add(boutons, BorderLayout.EAST);
        bas.add(erreurEditeur, BorderLayout.NORTH);

        page.add(entete, BorderLayout.NORTH);
        page.add(centre, BorderLayout.CENTER);
        page.add(bas, BorderLayout.SOUTH);
        return page;
    }

    private JPanel construireStructure() {
        JPanel carte = Style.carte();
        carte.setLayout(new BorderLayout(0, 10));
        carte.add(Style.texte("STRUCTURE", Font.BOLD, 13f, Style.GRIS), BorderLayout.NORTH);

        arbre.setRootVisible(false);
        arbre.setShowsRootHandles(true);
        arbre.setRowHeight(36);
        arbre.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
        arbre.setCellRenderer(new RenduArbre());
        arbre.addTreeSelectionListener(e -> majSelection());
        JScrollPane defilement = new JScrollPane(arbre);
        defilement.setBorder(BorderFactory.createEmptyBorder());
        carte.add(defilement, BorderLayout.CENTER);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        boutons.setOpaque(false);
        JButton section = Style.secondaire("+ Section");
        section.addActionListener(e -> demanderSection(courant == null ? null : courant.getRacine()));
        JButton sousSection = Style.secondaire("+ Sous-section");
        sousSection.addActionListener(e -> {
            Section s = sectionSelectionnee();
            if (s == null) {
                afficherErreur("Sélectionnez d'abord la section qui contiendra la sous-section.");
            } else {
                demanderSection(s);
            }
        });
        JButton question = Style.secondaire("+ Question");
        question.addActionListener(e -> champIntitule.requestFocusInWindow());
        boutons.add(section);
        boutons.add(sousSection);
        boutons.add(question);
        carte.add(boutons, BorderLayout.SOUTH);
        return carte;
    }

    private JPanel construireFormulaire() {
        JPanel carte = Style.carte();
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));

        // Élément sélectionné : ordre et suppression
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        entete.add(Style.texte("ÉLÉMENT SÉLECTIONNÉ", Font.BOLD, 13f, Style.GRIS), BorderLayout.WEST);
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        boutons.setOpaque(false);
        JButton monter = Style.secondaire("↑");
        monter.setToolTipText("Monter");
        monter.addActionListener(e -> deplacerSelection(-1));
        JButton descendre = Style.secondaire("↓");
        descendre.setToolTipText("Descendre");
        descendre.addActionListener(e -> deplacerSelection(+1));
        JButton retirer = Style.danger("Supprimer");
        retirer.addActionListener(e -> {
            ElementQuestionnaire el = elementSelectionne();
            if (el != null) {
                controleur.retirer(el);
            }
        });
        boutons.add(monter);
        boutons.add(descendre);
        boutons.add(retirer);
        entete.add(boutons, BorderLayout.EAST);
        aligner(entete);
        carte.add(entete);
        carte.add(Box.createVerticalStrut(6));
        aligner(detailSelection);
        carte.add(detailSelection);

        carte.add(Box.createVerticalStrut(14));
        JLabel titreForm = Style.texte("NOUVELLE QUESTION", Font.BOLD, 13f, Style.GRIS);
        aligner(titreForm);
        carte.add(titreForm);
        aligner(cibleQuestion);
        carte.add(cibleQuestion);
        carte.add(Box.createVerticalStrut(6));

        carte.add(libelle("Intitulé"));
        champIntitule.setFont(Style.police(Font.PLAIN, 14f));
        champIntitule.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        aligner(champIntitule);
        carte.add(champIntitule);
        carte.add(Box.createVerticalStrut(8));

        carte.add(libelle("Type"));
        JPanel ligneType = new JPanel(new BorderLayout(12, 0));
        ligneType.setOpaque(false);
        ligneType.add(choixType, BorderLayout.CENTER);
        caseObligatoire.setOpaque(false);
        ligneType.add(caseObligatoire, BorderLayout.EAST);
        ligneType.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        aligner(ligneType);
        carte.add(ligneType);
        carte.add(Box.createVerticalStrut(8));

        carte.add(libelle("Propositions (une par ligne, au moins 2 pour une question à choix)"));
        champPropositions.setFont(Style.police(Font.PLAIN, 14f));
        JScrollPane defil = new JScrollPane(champPropositions);
        defil.setPreferredSize(new Dimension(200, 90));
        defil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        aligner(defil);
        carte.add(defil);
        choixType.addActionListener(e ->
                champPropositions.setEnabled(!Question.OUVERTE.equals(choixType.getSelectedItem())));
        carte.add(Box.createVerticalStrut(10));

        JButton ajouter = Style.primaire("Ajouter la question");
        ajouter.addActionListener(e -> ajouterQuestion());
        aligner(ajouter);
        carte.add(ajouter);
        carte.add(Box.createVerticalGlue());
        return carte;
    }

    private static JLabel libelle(String texte) {
        JLabel l = Style.texte(texte, Font.BOLD, 13f, Style.GRIS);
        aligner(l);
        return l;
    }

    private static void aligner(javax.swing.JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void demanderSection(Section parent) {
        if (parent == null) {
            return;
        }
        String invite = parent == courant.getRacine() ? "Titre de la section" : "Titre de la sous-section de « "
                + parent.getTitre() + " »";
        String titre = JOptionPane.showInputDialog(this, invite, "Nouvelle section", JOptionPane.PLAIN_MESSAGE);
        if (titre != null) {
            controleur.ajouterSection(titre, parent);
        }
    }

    private void ajouterQuestion() {
        if (courant == null) {
            return;
        }
        Section conteneur = sectionCible();
        List<String> propositions = new ArrayList<>();
        if (champPropositions.isEnabled()) {
            propositions.addAll(Arrays.asList(champPropositions.getText().split("\\R")));
        }
        controleur.ajouterQuestion(conteneur, (String) choixType.getSelectedItem(),
                champIntitule.getText(), caseObligatoire.isSelected(), propositions);
    }

    private void deplacerSelection(int sens) {
        ElementQuestionnaire el = elementSelectionne();
        if (el == null || courant == null) {
            return;
        }
        Section parent = courant.getRacine().trouverParent(el);
        int position = parent.getEnfants().indexOf(el) + sens;
        if (position >= 0 && position < parent.getEnfants().size()) {
            controleur.deplacer(el, position);
        }
    }

    private ElementQuestionnaire elementSelectionne() {
        TreePath chemin = arbre.getSelectionPath();
        if (chemin == null) {
            return null;
        }
        Object o = ((DefaultMutableTreeNode) chemin.getLastPathComponent()).getUserObject();
        return o instanceof Style.Entree en ? en.element() : null;
    }

    private Section sectionSelectionnee() {
        return elementSelectionne() instanceof Section s ? s : null;
    }

    /** Section qui recevra la nouvelle question : la section sélectionnée, celle de la question sélectionnée, ou la racine. */
    private Section sectionCible() {
        ElementQuestionnaire el = elementSelectionne();
        if (el instanceof Section s) {
            return s;
        }
        if (el != null) {
            Section p = courant.getRacine().trouverParent(el);
            if (p != null) {
                return p;
            }
        }
        return courant.getRacine();
    }

    private void majSelection() {
        if (courant == null) {
            return;
        }
        ElementQuestionnaire el = elementSelectionne();
        if (el == null) {
            detailSelection.setText("Aucun élément sélectionné.");
        } else if (el instanceof Section s) {
            detailSelection.setText("<html>Section « " + echapper(s.getTitre()) + " » — "
                    + s.compterQuestions() + " question(s)</html>");
        } else if (el instanceof Question k) {
            StringBuilder sb = new StringBuilder("<html><div style='width:360px'><b>")
                    .append(echapper(k.getIntitule())).append("</b><br>")
                    .append(k.getType()).append(k.estObligatoire() ? " · obligatoire" : " · facultative");
            if (k instanceof QuestionFermee qf) {
                sb.append("<br>Propositions : ");
                for (int i = 0; i < qf.getPropositions().size(); i++) {
                    sb.append(i > 0 ? ", " : "").append(echapper(qf.getPropositions().get(i).getLibelle()));
                }
            }
            detailSelection.setText(sb.append("</div></html>").toString());
        }
        Section cible = sectionCible();
        cibleQuestion.setText("Sera ajoutée dans : " + (cible == courant.getRacine()
                ? "le questionnaire (hors section)" : "« " + cible.getTitre() + " »"));
    }

    private void reconstruireArbre(ElementQuestionnaire aSelectionner) {
        noeudRacine.removeAllChildren();
        Map<ElementQuestionnaire, DefaultMutableTreeNode> noeuds = new IdentityHashMap<>();
        noeuds.put(courant.getRacine(), noeudRacine);
        for (Style.Entree en : Style.aplatir(courant.getRacine())) {
            DefaultMutableTreeNode n = new DefaultMutableTreeNode(en);
            noeuds.get(en.parent()).add(n);
            noeuds.put(en.element(), n);
        }
        modeleArbre.reload();
        for (int i = 0; i < arbre.getRowCount(); i++) {
            arbre.expandRow(i);
        }
        DefaultMutableTreeNode cible = aSelectionner == null ? null : noeuds.get(aSelectionner);
        if (cible != null && cible != noeudRacine) {
            TreePath chemin = new TreePath(cible.getPath());
            arbre.setSelectionPath(chemin);
            arbre.scrollPathToVisible(chemin);
        } else {
            arbre.clearSelection();
        }
        majSelection();
    }

    /** Rendu « § 1.1 Titre » pour une section, « ? Intitulé — type » pour une question. */
    private static final class RenduArbre extends DefaultTreeCellRenderer {
        @Override
        public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel, boolean expanded,
                                                      boolean leaf, int row, boolean hasFocus) {
            super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);
            setIcon(null);
            Object o = ((DefaultMutableTreeNode) value).getUserObject();
            if (o instanceof Style.Entree en) {
                if (en.element() instanceof Section s) {
                    setText("§ " + Style.libelleSection(en.numero(), s));
                    setFont(Style.police(Font.BOLD, 14f));
                    setForeground(sel ? Color.WHITE : Style.TEXTE);
                } else if (en.element() instanceof Question k) {
                    setText("?  " + k.getIntitule() + (k.estObligatoire() ? " *" : "")
                            + "     — " + k.getType());
                    setFont(Style.police(Font.PLAIN, 14f));
                    setForeground(sel ? Color.WHITE : Style.TEXTE);
                }
            }
            return this;
        }
    }

    // =====================================================================
    // Méthodes appelées par le contrôleur (diagramme MVC)
    // =====================================================================

    /** Ouvre l'éditeur sur le questionnaire (en brouillon). */
    public void afficherQuestionnaire(Questionnaire q) {
        courant = q;
        champTitre.setText(q.getTitre());
        champDescription.setText(q.getDescription());
        zoneBadge.removeAll();
        zoneBadge.add(Style.badgeEtat(q.getEtat()));
        zoneBadge.revalidate();
        erreurEditeur.setText(" ");
        viderFormulaire();
        reconstruireArbre(null);
        cartes.show(this, EDITEUR);
    }

    public void afficherSection(Section s) {
        erreurEditeur.setText(" ");
        reconstruireArbre(s);
    }

    public void afficherQuestion(Question k) {
        erreurEditeur.setText(" ");
        viderFormulaire();
        reconstruireArbre(k);
    }

    public void afficherErreur(String message) {
        erreurEditeur.setText(message);
        erreurListe.setText(message);
    }

    /** Message d'erreur actuellement affiché (vide si aucun). */
    public String getMessageErreur() {
        return erreurEditeur.getText().isBlank() ? "" : erreurEditeur.getText();
    }

    private void viderFormulaire() {
        champIntitule.setText("");
        champPropositions.setText("");
        caseObligatoire.setSelected(false);
    }

    static String echapper(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
