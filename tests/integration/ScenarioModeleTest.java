package integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import modele.Modele;
import modele.Resultats;
import modele.questionnaire.EtatQuestionnaire;
import modele.questionnaire.Question;
import modele.questionnaire.QuestionChoixMultiple;
import modele.questionnaire.QuestionChoixUnique;
import modele.questionnaire.QuestionOuverte;
import modele.questionnaire.Questionnaire;
import modele.questionnaire.Section;
import modele.reponse.ReponseChoix;
import modele.reponse.ReponseTexte;
import modele.reponse.Soumission;

/** Scénario complet au niveau du modèle : créer, ouvrir, répondre, soumettre, résultats, supprimer. */
class ScenarioModeleTest {

    @TempDir
    Path dossier;

    @Test
    @DisplayName("Cycle de vie complet d'un questionnaire")
    void scenarioComplet() {
        Modele modele = new Modele(dossier);

        // 1. Création et composition (séquence A)
        Questionnaire q = modele.creerQuestionnaire("Vie étudiante sur le campus",
                "Parlez-nous de votre quotidien sur le campus.");
        Section logement = modele.ajouterSection("Logement", q.getRacine());
        Section transports = modele.ajouterSection("Transports", logement);
        Section remarques = modele.ajouterSection("Remarques", q.getRacine());
        QuestionChoixUnique ou = (QuestionChoixUnique) modele.ajouterQuestion(logement, Question.CHOIX_UNIQUE,
                "Où habitez-vous ?", true, List.of("Résidence", "Famille", "Colocation"));
        QuestionChoixMultiple moyens = (QuestionChoixMultiple) modele.ajouterQuestion(transports,
                Question.CHOIX_MULTIPLE, "Quels moyens utilisez-vous ?", true, List.of("Bus", "Vélo", "Voiture"));
        QuestionOuverte sugg = (QuestionOuverte) modele.ajouterQuestion(remarques, Question.OUVERTE,
                "Vos suggestions", false, List.of());
        modele.deplacer(transports, 0); // la sous-section passe avant la question
        assertEquals(List.of(moyens, ou, sugg), q.getQuestions());
        assertEquals(3, q.getRacine().compterQuestions());
        assertTrue(modele.getQuestionnairesVisibles().isEmpty()); // brouillon invisible

        // 2. Ouverture
        modele.ouvrir(q);
        assertEquals(EtatQuestionnaire.OUVERT, q.getEtat());
        assertEquals(List.of(q), modele.getQuestionnairesVisibles());

        // 3. Réponse invalide (séquence B, alternative)
        Questionnaire demande = modele.demanderQuestionnaire(q);
        Soumission s1 = new Soumission();
        s1.ajouterReponse(ou, new ReponseChoix(List.of(ou.getPropositions().get(0))));
        List<String> erreurs = modele.soumettre(demande, s1);
        assertEquals(1, erreurs.size());
        assertTrue(erreurs.get(0).contains("Quels moyens"));
        assertEquals(0, q.nombreReponses());

        // 4. Correction puis soumission valide
        s1.ajouterReponse(moyens, new ReponseChoix(List.of(moyens.getPropositions().get(0),
                moyens.getPropositions().get(1))));
        s1.ajouterReponse(sugg, new ReponseTexte("Plus de vélos en libre-service."));
        assertTrue(modele.soumettre(demande, s1).isEmpty());

        Soumission s2 = new Soumission();
        s2.ajouterReponse(ou, new ReponseChoix(List.of(ou.getPropositions().get(2))));
        s2.ajouterReponse(moyens, new ReponseChoix(List.of(moyens.getPropositions().get(0))));
        assertTrue(modele.soumettre(q, s2).isEmpty());
        assertEquals(2, q.nombreReponses());

        // 5. Clôture : plus de réponse acceptée
        modele.clore(q);
        Soumission s3 = new Soumission();
        s3.ajouterReponse(ou, new ReponseChoix(List.of(ou.getPropositions().get(0))));
        s3.ajouterReponse(moyens, new ReponseChoix(List.of(moyens.getPropositions().get(0))));
        assertFalse(modele.soumettre(q, s3).isEmpty());
        assertEquals(2, q.nombreReponses());

        // 6. Résultats (séquence C)
        Resultats r = modele.calculerResultats(q);
        assertEquals(2, r.getNombreReponses());
        assertEquals(2, r.getSelections(moyens.getPropositions().get(0))); // Bus
        assertEquals(1, r.getSelections(moyens.getPropositions().get(1))); // Vélo
        assertEquals(0, r.getSelections(moyens.getPropositions().get(2))); // Voiture
        assertEquals(1, r.getSelections(ou.getPropositions().get(0)));
        assertEquals(1, r.getSelections(ou.getPropositions().get(2)));
        assertEquals(List.of("Plus de vélos en libre-service."), r.getTextes(sugg));

        // 7. Suppression : questionnaire et fichier disparaissent
        Path fichier = modele.getDepot().fichier(q);
        assertTrue(Files.exists(fichier));
        modele.supprimerQuestionnaire(q);
        assertTrue(modele.getQuestionnaires().isEmpty());
        assertFalse(Files.exists(fichier));
    }
}
