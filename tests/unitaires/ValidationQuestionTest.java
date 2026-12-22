package unitaires;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import modele.questionnaire.Proposition;
import modele.questionnaire.Question;
import modele.questionnaire.QuestionChoixMultiple;
import modele.questionnaire.QuestionChoixUnique;
import modele.questionnaire.QuestionOuverte;
import modele.reponse.ReponseChoix;
import modele.reponse.ReponseTexte;
import modele.reponse.Soumission;

class ValidationQuestionTest {

    private static Soumission avec(Question q, modele.reponse.Reponse r) {
        Soumission s = new Soumission();
        s.ajouterReponse(q, r);
        return s;
    }

    // ----- Construction -----

    @Test
    @DisplayName("Intitulé vide refusé")
    void intituleVide() {
        assertThrows(IllegalArgumentException.class, () -> new QuestionOuverte("  ", true));
        assertThrows(IllegalArgumentException.class, () -> new QuestionOuverte(null, true));
    }

    @Test
    @DisplayName("Question à choix : moins de 2 propositions refusé (les propositions vides ne comptent pas)")
    void propositionsInsuffisantes() {
        assertThrows(IllegalArgumentException.class, () -> new QuestionChoixUnique("Q", true, List.of("A")));
        assertThrows(IllegalArgumentException.class, () -> new QuestionChoixMultiple("Q", true, List.of("A", " ")));
        assertThrows(IllegalArgumentException.class, () -> new QuestionChoixMultiple("Q", true, null));
        assertEquals(2, new QuestionChoixUnique("Q", true, List.of("A", "B")).getPropositions().size());
    }

    @Test
    @DisplayName("Types de questions")
    void types() {
        assertEquals(Question.OUVERTE, new QuestionOuverte("Q", false).getType());
        assertEquals(Question.CHOIX_UNIQUE, new QuestionChoixUnique("Q", false, List.of("A", "B")).getType());
        assertEquals(Question.CHOIX_MULTIPLE, new QuestionChoixMultiple("Q", false, List.of("A", "B")).getType());
    }

    // ----- Obligatoire / facultative -----

    @Test
    @DisplayName("Question obligatoire sans réponse : erreur")
    void obligatoireSansReponse() {
        QuestionOuverte q = new QuestionOuverte("Vos suggestions", true);
        List<String> erreurs = q.verifier(new Soumission());
        assertEquals(1, erreurs.size());
        assertTrue(erreurs.get(0).contains("Vos suggestions"));
    }

    @Test
    @DisplayName("Question obligatoire avec texte blanc : erreur")
    void obligatoireTexteBlanc() {
        QuestionOuverte q = new QuestionOuverte("Q", true);
        assertEquals(1, q.verifier(avec(q, new ReponseTexte("   "))).size());
    }

    @Test
    @DisplayName("Question facultative sans réponse : pas d'erreur")
    void facultativeSansReponse() {
        QuestionOuverte q = new QuestionOuverte("Q", false);
        assertTrue(q.verifier(new Soumission()).isEmpty());
        QuestionChoixMultiple m = new QuestionChoixMultiple("M", false, List.of("A", "B"));
        assertTrue(m.verifier(avec(m, new ReponseChoix(List.of()))).isEmpty());
    }

    @Test
    @DisplayName("Question ouverte avec texte : valide")
    void ouverteValide() {
        QuestionOuverte q = new QuestionOuverte("Q", true);
        assertTrue(q.verifier(avec(q, new ReponseTexte("Bonjour"))).isEmpty());
    }

    // ----- Choix unique -----

    @Test
    @DisplayName("Choix unique : une proposition => valide")
    void choixUniqueValide() {
        QuestionChoixUnique q = new QuestionChoixUnique("Q", true, List.of("A", "B", "C"));
        Proposition b = q.getPropositions().get(1);
        assertTrue(q.verifier(avec(q, new ReponseChoix(List.of(b)))).isEmpty());
    }

    @Test
    @DisplayName("Choix unique : plusieurs propositions => erreur")
    void choixUniquePlusieurs() {
        QuestionChoixUnique q = new QuestionChoixUnique("Q", false, List.of("A", "B"));
        List<Proposition> deux = q.getPropositions();
        assertEquals(1, q.verifier(avec(q, new ReponseChoix(deux))).size());
        assertFalse(q.accepte(new ReponseChoix(deux)));
    }

    @Test
    @DisplayName("Choix unique obligatoire sans sélection => erreur")
    void choixUniqueVide() {
        QuestionChoixUnique q = new QuestionChoixUnique("Q", true, List.of("A", "B"));
        assertEquals(1, q.verifier(avec(q, new ReponseChoix(List.of()))).size());
    }

    // ----- Choix multiple -----

    @Test
    @DisplayName("Choix multiple : plusieurs propositions => valide")
    void choixMultipleValide() {
        QuestionChoixMultiple q = new QuestionChoixMultiple("Q", true, List.of("Bus", "Vélo", "Voiture"));
        assertTrue(q.verifier(avec(q, new ReponseChoix(q.getPropositions().subList(0, 2)))).isEmpty());
    }

    @Test
    @DisplayName("Choix multiple obligatoire sans sélection => erreur")
    void choixMultipleVide() {
        QuestionChoixMultiple q = new QuestionChoixMultiple("Q", true, List.of("A", "B"));
        assertEquals(1, q.verifier(avec(q, new ReponseChoix(List.of()))).size());
    }

    // ----- Réponses incohérentes -----

    @Test
    @DisplayName("Proposition d'une autre question => erreur")
    void propositionEtrangere() {
        QuestionChoixMultiple q = new QuestionChoixMultiple("Q", true, List.of("A", "B"));
        QuestionChoixMultiple autre = new QuestionChoixMultiple("Autre", true, List.of("A", "B"));
        assertEquals(1, q.verifier(avec(q, new ReponseChoix(List.of(autre.getPropositions().get(0))))).size());
    }

    @Test
    @DisplayName("Mauvais type de réponse => erreur")
    void mauvaisTypeDeReponse() {
        QuestionOuverte o = new QuestionOuverte("O", false);
        QuestionChoixUnique u = new QuestionChoixUnique("U", false, List.of("A", "B"));
        assertEquals(1, o.verifier(avec(o, new ReponseChoix(List.of(u.getPropositions().get(0))))).size());
        assertEquals(1, u.verifier(avec(u, new ReponseTexte("A"))).size());
    }
}
