package unitaires;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import modele.questionnaire.ElementQuestionnaire;
import modele.questionnaire.Question;
import modele.questionnaire.QuestionChoixMultiple;
import modele.questionnaire.QuestionChoixUnique;
import modele.questionnaire.QuestionOuverte;
import modele.questionnaire.Section;
import modele.reponse.ReponseChoix;
import modele.reponse.ReponseTexte;
import modele.reponse.Soumission;

/**
 * Arbre de la maquette :
 * racine
 *  ├─ 1. Logement : « Où habitez-vous ? » (unique, obligatoire)
 *  │    └─ 1.1 Transports : « Quels moyens ? » (multiple, obligatoire)
 *  └─ 2. Remarques : « Vos suggestions » (ouverte, facultative)
 */
class CompositeTest {

    private Section racine;
    private Section logement;
    private Section transports;
    private Section remarques;
    private QuestionChoixUnique ouHabitez;
    private QuestionChoixMultiple moyens;
    private QuestionOuverte suggestions;

    @BeforeEach
    void construire() {
        racine = new Section("Vie étudiante");
        logement = new Section("Logement");
        transports = new Section("Transports");
        remarques = new Section("Remarques");
        ouHabitez = new QuestionChoixUnique("Où habitez-vous ?", true, List.of("Résidence", "Famille", "Colocation"));
        moyens = new QuestionChoixMultiple("Quels moyens utilisez-vous ?", true, List.of("Bus", "Vélo", "Voiture"));
        suggestions = new QuestionOuverte("Vos suggestions", false);

        racine.ajouter(logement);
        racine.ajouter(remarques);
        logement.ajouter(ouHabitez);
        logement.ajouter(transports);
        transports.ajouter(moyens);
        remarques.ajouter(suggestions);
    }

    @Test
    @DisplayName("getQuestions() parcourt l'arbre en profondeur, dans l'ordre d'affichage")
    void getQuestionsRecursif() {
        assertEquals(List.of(ouHabitez, moyens, suggestions), racine.getQuestions());
        assertEquals(List.of(ouHabitez, moyens), logement.getQuestions());
        assertEquals(List.of(suggestions), suggestions.getQuestions());
    }

    @Test
    @DisplayName("compterQuestions() est récursif")
    void compterQuestions() {
        assertEquals(3, racine.compterQuestions());
        assertEquals(2, logement.compterQuestions());
        assertEquals(1, transports.compterQuestions());
        assertEquals(0, new Section("Vide").compterQuestions());
    }

    @Test
    @DisplayName("verifier() collecte les erreurs de toutes les sous-sections")
    void verifierRecursif() {
        List<String> erreurs = racine.verifier(new Soumission());
        assertEquals(2, erreurs.size()); // les deux obligatoires ; la question ouverte est facultative
        assertTrue(erreurs.get(1).contains("Quels moyens"));
    }

    @Test
    @DisplayName("verifier() sans erreur quand les obligatoires sont remplies")
    void verifierValide() {
        Soumission s = new Soumission();
        s.ajouterReponse(ouHabitez, new ReponseChoix(List.of(ouHabitez.getPropositions().get(0))));
        s.ajouterReponse(moyens, new ReponseChoix(moyens.getPropositions()));
        s.ajouterReponse(suggestions, new ReponseTexte(""));
        assertTrue(racine.verifier(s).isEmpty());
    }

    @Test
    @DisplayName("Polymorphisme : une Section et une Question se manipulent comme ElementQuestionnaire")
    void polymorphisme() {
        List<ElementQuestionnaire> elements = List.of(logement, suggestions);
        int total = 0;
        for (ElementQuestionnaire e : elements) {
            total += e.compterQuestions();
        }
        assertEquals(3, total);
    }

    @Test
    @DisplayName("deplacer() change l'ordre d'affichage")
    void deplacer() {
        racine.deplacer(remarques, 0);
        assertEquals(List.of(remarques, logement), racine.getEnfants());
        assertEquals(List.of(suggestions, ouHabitez, moyens), racine.getQuestions());
        logement.deplacer(ouHabitez, 1);
        assertEquals(List.of(transports, ouHabitez), logement.getEnfants());
    }

    @Test
    @DisplayName("deplacer() refuse une position invalide ou un élément étranger")
    void deplacerInvalide() {
        assertThrows(IllegalArgumentException.class, () -> racine.deplacer(remarques, 5));
        assertThrows(IllegalArgumentException.class, () -> racine.deplacer(remarques, -1));
        assertThrows(IllegalArgumentException.class, () -> racine.deplacer(moyens, 0));
    }

    @Test
    @DisplayName("retirer() enlève un sous-arbre")
    void retirer() {
        logement.retirer(transports);
        assertEquals(2, racine.compterQuestions());
        assertFalse(racine.contient(moyens));
        assertThrows(IllegalArgumentException.class, () -> logement.retirer(transports));
    }

    @Test
    @DisplayName("contient() et trouverParent() parcourent l'arbre")
    void recherche() {
        assertTrue(racine.contient(moyens));
        assertFalse(remarques.contient(moyens));
        assertSame(transports, racine.trouverParent(moyens));
        assertSame(racine, racine.trouverParent(logement));
        assertNull(racine.trouverParent(racine));
    }

    @Test
    @DisplayName("Une section ne peut pas se contenir elle-même (pas de cycle)")
    void pasDeCycle() {
        assertThrows(IllegalArgumentException.class, () -> logement.ajouter(logement));
        assertThrows(IllegalArgumentException.class, () -> transports.ajouter(racine));
    }

    @Test
    @DisplayName("Titre de section obligatoire ; liste des enfants non modifiable de l'extérieur")
    void encapsulation() {
        assertThrows(IllegalArgumentException.class, () -> new Section(" "));
        assertThrows(UnsupportedOperationException.class, () -> racine.getEnfants().clear());
        Question q = suggestions;
        assertEquals(List.of(q), q.getQuestions());
    }
}
