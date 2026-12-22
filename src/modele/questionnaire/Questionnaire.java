package modele.questionnaire;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import modele.reponse.Reponse;
import modele.reponse.ReponseChoix;
import modele.reponse.ReponseTexte;
import modele.reponse.Soumission;

/**
 * Questionnaire : titre, description, état, arbre de sections (racine) et soumissions.
 * Cycle de vie : BROUILLON -> OUVERT <-> CLOTURE. Structure modifiable uniquement en BROUILLON.
 */
public class Questionnaire implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id = UUID.randomUUID().toString();
    private final LocalDateTime dateCreation = LocalDateTime.now();
    private String titre;
    private String description;
    private EtatQuestionnaire etat = EtatQuestionnaire.BROUILLON;
    private final Section racine;
    private final List<Soumission> soumissions = new ArrayList<>();

    public Questionnaire(String titre, String description) {
        this.titre = validerTitre(titre);
        this.description = description == null ? "" : description.trim();
        this.racine = new Section(this.titre);
    }

    private static String validerTitre(String titre) {
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre du questionnaire est obligatoire.");
        }
        return titre.trim();
    }

    // ----- Informations -----

    public String getId() {
        return id;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public EtatQuestionnaire getEtat() {
        return etat;
    }

    public void setTitre(String titre) {
        verifierModifiable();
        this.titre = validerTitre(titre);
    }

    public void setDescription(String description) {
        verifierModifiable();
        this.description = description == null ? "" : description.trim();
    }

    // ----- États -----

    public void ouvrir() {
        if (etat != EtatQuestionnaire.BROUILLON) {
            throw new IllegalStateException("Seul un brouillon peut être ouvert.");
        }
        if (racine.compterQuestions() == 0) {
            throw new IllegalStateException(
                    "Le questionnaire doit contenir au moins une question pour être ouvert.");
        }
        etat = EtatQuestionnaire.OUVERT;
    }

    public void clore() {
        if (etat != EtatQuestionnaire.OUVERT) {
            throw new IllegalStateException("Seul un questionnaire ouvert peut être clos.");
        }
        etat = EtatQuestionnaire.CLOTURE;
    }

    public void rouvrir() {
        if (etat != EtatQuestionnaire.CLOTURE) {
            throw new IllegalStateException("Seul un questionnaire clos peut être rouvert.");
        }
        etat = EtatQuestionnaire.OUVERT;
    }

    public boolean estOuvert() {
        return etat == EtatQuestionnaire.OUVERT;
    }

    public boolean estModifiable() {
        return etat == EtatQuestionnaire.BROUILLON;
    }

    private void verifierModifiable() {
        if (!estModifiable()) {
            throw new IllegalStateException(
                    "La structure ne peut être modifiée que lorsque le questionnaire est en brouillon.");
        }
    }

    // ----- Structure -----

    public Section getRacine() {
        return racine;
    }

    public List<Question> getQuestions() {
        return racine.getQuestions();
    }

    public List<String> verifier(Soumission s) {
        return racine.verifier(s);
    }

    // ----- Soumissions -----

    /** Enregistre une soumission valide. Elle devient définitive (non modifiable). */
    public void ajouterSoumission(Soumission s) {
        if (!estOuvert()) {
            throw new IllegalStateException("Ce questionnaire n'accepte pas de réponses.");
        }
        if (s == null || s.estEnregistree()) {
            throw new IllegalArgumentException("Soumission absente ou déjà enregistrée.");
        }
        List<String> erreurs = verifier(s);
        if (!erreurs.isEmpty()) {
            throw new IllegalArgumentException(String.join("\n", erreurs));
        }
        s.marquerEnregistree();
        soumissions.add(s);
    }

    public List<Soumission> getSoumissions() {
        return Collections.unmodifiableList(soumissions);
    }

    public int nombreReponses() {
        return soumissions.size();
    }

    /** Nombre de sélections par proposition (toutes les propositions présentes, éventuellement à 0). */
    public Map<Proposition, Integer> compterSelections(QuestionFermee q) {
        Map<Proposition, Integer> compte = new LinkedHashMap<>();
        for (Proposition p : q.getPropositions()) {
            compte.put(p, 0);
        }
        for (Soumission s : soumissions) {
            Reponse r = s.getReponse(q);
            if (r instanceof ReponseChoix rc) {
                for (Proposition p : rc.getSelection()) {
                    compte.computeIfPresent(p, (cle, n) -> n + 1);
                }
            }
        }
        return compte;
    }

    /** Réponses textuelles non vides à une question ouverte, dans l'ordre des soumissions. */
    public List<String> reponsesTextuelles(QuestionOuverte q) {
        List<String> textes = new ArrayList<>();
        for (Soumission s : soumissions) {
            Reponse r = s.getReponse(q);
            if (r instanceof ReponseTexte rt && !rt.estVide()) {
                textes.add(rt.getTexte());
            }
        }
        return textes;
    }

    @Override
    public String toString() {
        return titre;
    }
}
