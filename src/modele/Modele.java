package modele;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import modele.questionnaire.ElementQuestionnaire;
import modele.questionnaire.EtatQuestionnaire;
import modele.questionnaire.Proposition;
import modele.questionnaire.Question;
import modele.questionnaire.QuestionChoixMultiple;
import modele.questionnaire.QuestionChoixUnique;
import modele.questionnaire.QuestionFermee;
import modele.questionnaire.QuestionOuverte;
import modele.questionnaire.Questionnaire;
import modele.questionnaire.Section;
import modele.reponse.Soumission;

/**
 * Façade du modèle. Ne dépend ni de Swing ni des contrôleurs.
 * Les erreurs métier sont signalées par IllegalArgumentException (saisie invalide)
 * ou IllegalStateException (action interdite dans l'état courant).
 */
public class Modele {

    private final List<Questionnaire> questionnaires = new ArrayList<>();
    private final Depot depot;
    private final VerificateurCode verificateur;

    public Modele(Path dossierDonnees) {
        this(dossierDonnees, new VerificateurCode());
    }

    public Modele(Path dossierDonnees, VerificateurCode verificateur) {
        this.depot = new Depot(dossierDonnees);
        this.verificateur = verificateur;
    }

    public Depot getDepot() {
        return depot;
    }

    // ----- Accès -----

    public boolean verifierCode(String code) {
        return verificateur.verifier(code);
    }

    // ----- Questionnaires -----

    public Questionnaire creerQuestionnaire(String titre, String description) {
        Questionnaire q = new Questionnaire(titre, description);
        questionnaires.add(q);
        depot.sauvegarder(q);
        return q;
    }

    public void modifierInfos(Questionnaire q, String titre, String description) {
        q.setTitre(titre);
        q.setDescription(description);
        depot.sauvegarder(q);
    }

    /** Supprime le questionnaire, ses soumissions et son fichier (possible dans tous les états). */
    public void supprimerQuestionnaire(Questionnaire q) {
        if (!questionnaires.remove(q)) {
            throw new IllegalArgumentException("Questionnaire inconnu.");
        }
        depot.supprimer(q);
    }

    public List<Questionnaire> getQuestionnaires() {
        return Collections.unmodifiableList(questionnaires);
    }

    /** Questionnaires visibles par un participant : ouverts et clos, jamais les brouillons. */
    public List<Questionnaire> getQuestionnairesVisibles() {
        return questionnaires.stream()
                .filter(q -> q.getEtat() != EtatQuestionnaire.BROUILLON)
                .toList();
    }

    /** Accès d'un participant à un questionnaire : refusé s'il n'est pas ouvert. */
    public Questionnaire demanderQuestionnaire(Questionnaire q) {
        if (q == null || !q.estOuvert()) {
            throw new IllegalStateException("Ce questionnaire est clos : il n'accepte plus de réponses.");
        }
        return q;
    }

    public static final String MESSAGE_DEJA_REPONDU =
            "Vous avez déjà répondu à ce questionnaire.";

    /** Comme demanderQuestionnaire(q), mais refusé aussi si le participant y a déjà répondu pendant sa session. */
    public Questionnaire demanderQuestionnaire(Questionnaire q, SessionParticipant session) {
        demanderQuestionnaire(q);
        if (session != null && session.aRepondu(q)) {
            throw new IllegalStateException(MESSAGE_DEJA_REPONDU);
        }
        return q;
    }

    // ----- Structure (uniquement en brouillon) -----

    /** Ajoute une section dans parent (la racine pour une section principale, une section pour une sous-section). */
    public Section ajouterSection(String titre, Section parent) {
        Questionnaire q = proprietaireModifiable(parent);
        Section s = new Section(titre);
        parent.ajouter(s);
        depot.sauvegarder(q);
        return s;
    }

    /** type : Question.CHOIX_UNIQUE, Question.CHOIX_MULTIPLE ou Question.OUVERTE. */
    public Question ajouterQuestion(Section conteneur, String type, String intitule,
                                    boolean obligatoire, List<String> propositions) {
        Questionnaire q = proprietaireModifiable(conteneur);
        Question k;
        if (Question.CHOIX_UNIQUE.equals(type)) {
            k = new QuestionChoixUnique(intitule, obligatoire, propositions);
        } else if (Question.CHOIX_MULTIPLE.equals(type)) {
            k = new QuestionChoixMultiple(intitule, obligatoire, propositions);
        } else if (Question.OUVERTE.equals(type)) {
            k = new QuestionOuverte(intitule, obligatoire);
        } else {
            throw new IllegalArgumentException("Type de question inconnu : " + type);
        }
        conteneur.ajouter(k);
        depot.sauvegarder(q);
        return k;
    }

    /** Déplace e à la position donnée parmi les enfants de sa section. */
    public void deplacer(ElementQuestionnaire e, int position) {
        Questionnaire q = proprietaireModifiable(e);
        Section parent = q.getRacine().trouverParent(e);
        parent.deplacer(e, position);
        depot.sauvegarder(q);
    }

    /** Retire e (section ou question) de sa section. */
    public void retirer(ElementQuestionnaire e) {
        Questionnaire q = proprietaireModifiable(e);
        Section parent = q.getRacine().trouverParent(e);
        if (parent == null) {
            throw new IllegalArgumentException("La section racine ne peut pas être retirée.");
        }
        parent.retirer(e);
        depot.sauvegarder(q);
    }

    private Questionnaire proprietaireModifiable(ElementQuestionnaire e) {
        for (Questionnaire q : questionnaires) {
            if (q.getRacine() == e || q.getRacine().contient(e)) {
                if (!q.estModifiable()) {
                    throw new IllegalStateException(
                            "La structure ne peut être modifiée que lorsque le questionnaire est en brouillon.");
                }
                return q;
            }
        }
        throw new IllegalArgumentException("Cet élément n'appartient à aucun questionnaire.");
    }

    // ----- Cycle de vie -----

    public void ouvrir(Questionnaire q) {
        q.ouvrir();
        depot.sauvegarder(q);
    }

    public void clore(Questionnaire q) {
        q.clore();
        depot.sauvegarder(q);
    }

    public void rouvrir(Questionnaire q) {
        q.rouvrir();
        depot.sauvegarder(q);
    }

    // ----- Réponses -----

    /**
     * Vérifie la soumission puis l'enregistre si elle est valide.
     * @return la liste des erreurs ; vide si la soumission a été enregistrée.
     */
    public List<String> soumettre(Questionnaire q, Soumission s) {
        if (q == null || !q.estOuvert()) {
            return List.of("Ce questionnaire est clos : il n'accepte plus de réponses.");
        }
        if (s == null || s.estEnregistree()) {
            return List.of("Cette soumission a déjà été enregistrée.");
        }
        List<String> erreurs = q.verifier(s);
        if (erreurs.isEmpty()) {
            q.ajouterSoumission(s);
            depot.sauvegarder(q);
        }
        return erreurs;
    }

    /**
     * Comme soumettre(q, s), dans le cadre d'une session participant :
     * refusé si le participant a déjà répondu à q ; sinon, une soumission enregistrée
     * est notée dans la session.
     */
    public List<String> soumettre(Questionnaire q, Soumission s, SessionParticipant session) {
        if (session != null && session.aRepondu(q)) {
            return List.of(MESSAGE_DEJA_REPONDU);
        }
        List<String> erreurs = soumettre(q, s);
        if (erreurs.isEmpty() && session != null) {
            session.enregistrerReponse(q);
        }
        return erreurs;
    }

    /** Résultats d'un questionnaire ouvert ou clos (refusé pour un brouillon). */
    public Resultats calculerResultats(Questionnaire q) {
        if (q.getEtat() == EtatQuestionnaire.BROUILLON) {
            throw new IllegalStateException("Aucun résultat pour un questionnaire en brouillon.");
        }
        Map<Proposition, Integer> selections = new HashMap<>();
        Map<Question, List<String>> textes = new HashMap<>();
        for (Question k : q.getQuestions()) {
            if (k instanceof QuestionFermee qf) {
                selections.putAll(q.compterSelections(qf));
            } else if (k instanceof QuestionOuverte qo) {
                textes.put(qo, q.reponsesTextuelles(qo));
            }
        }
        return new Resultats(q.nombreReponses(), selections, textes);
    }

    // ----- Persistance -----

    public void sauvegarder() {
        for (Questionnaire q : questionnaires) {
            depot.sauvegarder(q);
        }
    }

    public void charger() {
        questionnaires.clear();
        List<Questionnaire> lus = new ArrayList<>(depot.chargerTout());
        lus.sort(Comparator.comparing(Questionnaire::getDateCreation));
        questionnaires.addAll(lus);
    }
}
