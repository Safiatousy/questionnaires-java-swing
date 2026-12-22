package integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import modele.Modele;
import modele.Resultats;
import modele.questionnaire.EtatQuestionnaire;
import modele.questionnaire.Question;
import modele.questionnaire.QuestionChoixMultiple;
import modele.questionnaire.QuestionOuverte;
import modele.questionnaire.Questionnaire;
import modele.questionnaire.Section;
import modele.reponse.ReponseChoix;
import modele.reponse.ReponseTexte;
import modele.reponse.Soumission;

/** Sauvegarde puis relecture : un fichier par questionnaire, contenant aussi ses soumissions. */
class PersistanceTest {

    @TempDir
    Path dossier;

    private static long nbFichiers(Path dossier) throws Exception {
        try (Stream<Path> s = Files.list(dossier)) {
            return s.filter(p -> p.toString().endsWith(".ser")).count();
        }
    }

    @Test
    @DisplayName("Sauvegarde puis relecture : structure, état, soumissions et résultats identiques")
    void sauvegardeRelecture() throws Exception {
        Modele m1 = new Modele(dossier);
        Questionnaire q = m1.creerQuestionnaire("Satisfaction", "Donnez votre avis");
        Section repas = m1.ajouterSection("Les repas", q.getRacine());
        Section prix = m1.ajouterSection("Les prix", repas);
        QuestionChoixMultiple plats = (QuestionChoixMultiple) m1.ajouterQuestion(prix, Question.CHOIX_MULTIPLE,
                "Quels plats ?", true, List.of("Plat du jour", "Sandwich", "Salade"));
        QuestionOuverte avis = (QuestionOuverte) m1.ajouterQuestion(repas, Question.OUVERTE,
                "Votre avis", false, List.of());
        m1.ouvrir(q);
        Soumission s = new Soumission();
        s.ajouterReponse(plats, new ReponseChoix(List.of(plats.getPropositions().get(0), plats.getPropositions().get(2))));
        s.ajouterReponse(avis, new ReponseTexte("Très bien"));
        assertTrue(m1.soumettre(q, s).isEmpty());
        m1.creerQuestionnaire("Brouillon", ""); // second fichier
        assertEquals(2, nbFichiers(dossier));

        // Relecture par un autre Modele (comme au redémarrage de l'application)
        Modele m2 = new Modele(dossier);
        m2.charger();
        assertEquals(2, m2.getQuestionnaires().size());
        Questionnaire lu = m2.getQuestionnaires().get(0);
        assertEquals("Satisfaction", lu.getTitre());
        assertEquals("Donnez votre avis", lu.getDescription());
        assertEquals(EtatQuestionnaire.OUVERT, lu.getEtat());
        assertEquals(q.getId(), lu.getId());
        assertEquals(2, lu.getRacine().compterQuestions());
        Section repasLu = (Section) lu.getRacine().getEnfants().get(0);
        assertEquals("Les repas", repasLu.getTitre());
        assertInstanceOf(Section.class, repasLu.getEnfants().get(0));
        assertEquals(1, lu.nombreReponses());

        // Les références soumission -> question/proposition sont conservées après relecture
        QuestionChoixMultiple platsLu = (QuestionChoixMultiple) lu.getQuestions().get(0);
        QuestionOuverte avisLu = (QuestionOuverte) lu.getQuestions().get(1);
        Soumission sLu = lu.getSoumissions().get(0);
        assertTrue(sLu.estEnregistree());
        ReponseChoix rc = (ReponseChoix) sLu.getReponse(platsLu);
        assertSame(platsLu.getPropositions().get(0), rc.getSelection().get(0));

        Resultats r = m2.calculerResultats(lu);
        assertEquals(1, r.getNombreReponses());
        assertEquals(1, r.getSelections(platsLu.getPropositions().get(0)));
        assertEquals(0, r.getSelections(platsLu.getPropositions().get(1)));
        assertEquals(1, r.getSelections(platsLu.getPropositions().get(2)));
        assertEquals(List.of("Très bien"), r.getTextes(avisLu));

        // On peut continuer à soumettre après relecture, et cela est de nouveau sauvegardé
        Soumission s2 = new Soumission();
        s2.ajouterReponse(platsLu, new ReponseChoix(List.of(platsLu.getPropositions().get(1))));
        assertTrue(m2.soumettre(lu, s2).isEmpty());
        Modele m3 = new Modele(dossier);
        m3.charger();
        assertEquals(2, m3.getQuestionnaires().get(0).nombreReponses());
    }

    @Test
    @DisplayName("Supprimer un questionnaire supprime son fichier, et lui seul")
    void suppressionFichier() throws Exception {
        Modele m = new Modele(dossier);
        Questionnaire a = m.creerQuestionnaire("A", "");
        Questionnaire b = m.creerQuestionnaire("B", "");
        assertEquals(2, nbFichiers(dossier));
        m.supprimerQuestionnaire(a);
        assertEquals(1, nbFichiers(dossier));
        assertFalse(Files.exists(m.getDepot().fichier(a)));
        assertTrue(Files.exists(m.getDepot().fichier(b)));

        Modele relu = new Modele(dossier);
        relu.charger();
        assertEquals(1, relu.getQuestionnaires().size());
        assertEquals("B", relu.getQuestionnaires().get(0).getTitre());
    }

    @Test
    @DisplayName("Un fichier corrompu est ignoré sans bloquer le chargement")
    void fichierCorrompu() throws Exception {
        Modele m = new Modele(dossier);
        m.creerQuestionnaire("Valide", "");
        Files.writeString(dossier.resolve("corrompu.ser"), "pas un objet sérialisé");
        Modele relu = new Modele(dossier);
        relu.charger();
        assertEquals(1, relu.getQuestionnaires().size());
    }

    @Test
    @DisplayName("Dossier absent : aucun questionnaire, pas d'erreur")
    void dossierAbsent() {
        Modele m = new Modele(dossier.resolve("inexistant"));
        m.charger();
        assertTrue(m.getQuestionnaires().isEmpty());
    }
}
