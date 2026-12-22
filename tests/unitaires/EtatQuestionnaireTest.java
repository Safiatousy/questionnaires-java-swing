package unitaires;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import modele.Modele;
import modele.questionnaire.EtatQuestionnaire;
import modele.questionnaire.Question;
import modele.questionnaire.Questionnaire;
import modele.questionnaire.Section;
import modele.reponse.ReponseTexte;
import modele.reponse.Soumission;

class EtatQuestionnaireTest {

    @TempDir
    Path dossier;

    private Modele modele;
    private Questionnaire q;
    private Section section;

    @BeforeEach
    void init() {
        modele = new Modele(dossier);
        q = modele.creerQuestionnaire("Bilan", "desc");
        section = modele.ajouterSection("Général", q.getRacine());
    }

    private void ajouterUneQuestion() {
        modele.ajouterQuestion(section, Question.OUVERTE, "Avis ?", false, List.of());
    }

    @Test
    @DisplayName("Un questionnaire est créé en brouillon, modifiable")
    void etatInitial() {
        assertEquals(EtatQuestionnaire.BROUILLON, q.getEtat());
        assertTrue(q.estModifiable());
        assertFalse(q.estOuvert());
    }

    @Test
    @DisplayName("Titre de questionnaire vide refusé")
    void titreVide() {
        assertThrows(IllegalArgumentException.class, () -> modele.creerQuestionnaire("  ", "d"));
        assertThrows(IllegalArgumentException.class, () -> new Questionnaire(null, "d"));
    }

    @Test
    @DisplayName("ouvrir() refusé sans aucune question")
    void ouvrirSansQuestion() {
        assertThrows(IllegalStateException.class, () -> q.ouvrir());
        assertEquals(EtatQuestionnaire.BROUILLON, q.getEtat());
    }

    @Test
    @DisplayName("Brouillon -> Ouvert -> Clos -> Ouvert (rouvrir)")
    void cycleComplet() {
        ajouterUneQuestion();
        q.ouvrir();
        assertEquals(EtatQuestionnaire.OUVERT, q.getEtat());
        assertTrue(q.estOuvert());
        assertFalse(q.estModifiable());
        q.clore();
        assertEquals(EtatQuestionnaire.CLOTURE, q.getEtat());
        assertFalse(q.estOuvert());
        q.rouvrir();
        assertEquals(EtatQuestionnaire.OUVERT, q.getEtat());
    }

    @Test
    @DisplayName("Transitions interdites")
    void transitionsInterdites() {
        assertThrows(IllegalStateException.class, () -> q.clore());    // brouillon -> clos
        assertThrows(IllegalStateException.class, () -> q.rouvrir());  // brouillon -> rouvrir
        ajouterUneQuestion();
        q.ouvrir();
        assertThrows(IllegalStateException.class, () -> q.ouvrir());   // déjà ouvert
        assertThrows(IllegalStateException.class, () -> q.rouvrir()); // ouvert -> rouvrir
        q.clore();
        assertThrows(IllegalStateException.class, () -> q.clore());    // déjà clos
        assertThrows(IllegalStateException.class, () -> q.ouvrir());   // clos -> ouvrir (il faut rouvrir)
    }

    @Test
    @DisplayName("Structure non modifiable hors brouillon")
    void structureFigee() {
        ajouterUneQuestion();
        modele.ouvrir(q);
        assertThrows(IllegalStateException.class, () -> modele.ajouterSection("X", q.getRacine()));
        assertThrows(IllegalStateException.class,
                () -> modele.ajouterQuestion(section, Question.OUVERTE, "Y", false, List.of()));
        assertThrows(IllegalStateException.class, () -> modele.deplacer(section, 0));
        assertThrows(IllegalStateException.class, () -> modele.retirer(section));
        assertThrows(IllegalStateException.class, () -> q.setTitre("Autre"));
        modele.clore(q);
        assertThrows(IllegalStateException.class, () -> modele.ajouterSection("X", q.getRacine()));
    }

    @Test
    @DisplayName("Un questionnaire clos n'accepte plus de soumission ; rouvert, il en accepte à nouveau")
    void soumissionSelonEtat() {
        ajouterUneQuestion();
        assertThrows(IllegalStateException.class, () -> q.ajouterSoumission(new Soumission())); // brouillon
        modele.ouvrir(q);
        modele.clore(q);
        assertFalse(modele.soumettre(q, new Soumission()).isEmpty());
        assertEquals(0, q.nombreReponses());
        modele.rouvrir(q);
        Soumission s = new Soumission();
        s.ajouterReponse(q.getQuestions().get(0), new ReponseTexte("ok"));
        assertTrue(modele.soumettre(q, s).isEmpty());
        assertEquals(1, q.nombreReponses());
    }

    @Test
    @DisplayName("Participant : les brouillons ne sont jamais visibles")
    void visibilite() {
        Questionnaire ouvert = modele.creerQuestionnaire("Ouvert", "");
        modele.ajouterQuestion(ouvert.getRacine(), Question.OUVERTE, "Q", false, List.of());
        modele.ouvrir(ouvert);
        Questionnaire clos = modele.creerQuestionnaire("Clos", "");
        modele.ajouterQuestion(clos.getRacine(), Question.OUVERTE, "Q", false, List.of());
        modele.ouvrir(clos);
        modele.clore(clos);
        assertEquals(List.of(ouvert, clos), modele.getQuestionnairesVisibles());
        assertThrows(IllegalStateException.class, () -> modele.demanderQuestionnaire(clos));
        assertThrows(IllegalStateException.class, () -> modele.demanderQuestionnaire(q));
        assertEquals(ouvert, modele.demanderQuestionnaire(ouvert));
    }
}
