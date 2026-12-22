package modele.questionnaire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import modele.reponse.Soumission;

/**
 * Composite : une section contient des sections (sous-sections) et des questions,
 * dans un ordre d'affichage défini par la position dans la liste des enfants.
 */
public class Section extends ElementQuestionnaire {

    private static final long serialVersionUID = 1L;

    private final String titre;
    private final List<ElementQuestionnaire> enfants = new ArrayList<>();

    public Section(String titre) {
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre de la section est obligatoire.");
        }
        this.titre = titre.trim();
    }

    public String getTitre() {
        return titre;
    }

    public void ajouter(ElementQuestionnaire e) {
        if (e == null) {
            throw new IllegalArgumentException("Élément absent.");
        }
        if (e == this || (e instanceof Section s && s.contient(this))) {
            throw new IllegalArgumentException("Une section ne peut pas se contenir elle-même.");
        }
        enfants.add(e);
    }

    public void retirer(ElementQuestionnaire e) {
        if (!enfants.remove(e)) {
            throw new IllegalArgumentException("Cet élément n'appartient pas à la section.");
        }
    }

    /** Place l'élément e (enfant direct) à la position donnée (0 = premier). */
    public void deplacer(ElementQuestionnaire e, int position) {
        int index = enfants.indexOf(e);
        if (index < 0) {
            throw new IllegalArgumentException("Cet élément n'appartient pas à la section.");
        }
        if (position < 0 || position >= enfants.size()) {
            throw new IllegalArgumentException("Position invalide : " + position);
        }
        enfants.remove(index);
        enfants.add(position, e);
    }

    public List<ElementQuestionnaire> getEnfants() {
        return Collections.unmodifiableList(enfants);
    }

    /** Vrai si e est un descendant (direct ou non) de cette section. */
    public boolean contient(ElementQuestionnaire e) {
        for (ElementQuestionnaire enfant : enfants) {
            if (enfant == e || (enfant instanceof Section s && s.contient(e))) {
                return true;
            }
        }
        return false;
    }

    /** Renvoie la section qui contient directement e (cette section ou une descendante), ou null. */
    public Section trouverParent(ElementQuestionnaire e) {
        for (ElementQuestionnaire enfant : enfants) {
            if (enfant == e) {
                return this;
            }
            if (enfant instanceof Section s) {
                Section p = s.trouverParent(e);
                if (p != null) {
                    return p;
                }
            }
        }
        return null;
    }

    @Override
    public List<String> verifier(Soumission s) {
        List<String> erreurs = new ArrayList<>();
        for (ElementQuestionnaire enfant : enfants) {
            erreurs.addAll(enfant.verifier(s)); // appel polymorphe (récursion si Section)
        }
        return erreurs;
    }

    @Override
    public List<Question> getQuestions() {
        List<Question> questions = new ArrayList<>();
        for (ElementQuestionnaire enfant : enfants) {
            questions.addAll(enfant.getQuestions());
        }
        return questions;
    }

    @Override
    public int compterQuestions() {
        int total = 0;
        for (ElementQuestionnaire enfant : enfants) {
            total += enfant.compterQuestions();
        }
        return total;
    }

    @Override
    public String toString() {
        return titre;
    }
}
