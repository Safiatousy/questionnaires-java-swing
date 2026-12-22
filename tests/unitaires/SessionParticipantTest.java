package unitaires;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import modele.Modele;
import modele.SessionParticipant;
import modele.questionnaire.Question;
import modele.questionnaire.Questionnaire;
import modele.reponse.ReponseTexte;
import modele.reponse.Soumission;

/** Un participant ne répond qu'une fois à chaque questionnaire pendant sa session. */
class SessionParticipantTest {

    @TempDir
    Path dossier;

    private Modele modele;
    private Questionnaire q1;
    private Questionnaire q2;

    @BeforeEach
    void init() {
        modele = new Modele(dossier);
        q1 = ouvert("Q1");
        q2 = ouvert("Q2");
    }

    private Questionnaire ouvert(String titre) {
        Questionnaire q = modele.creerQuestionnaire(titre, "");
        modele.ajouterQuestion(q.getRacine(), Question.OUVERTE, "Avis", true, List.of());
        modele.ouvrir(q);
        return q;
    }

    private Soumission reponse(Questionnaire q) {
        Soumission s = new Soumission();
        s.ajouterReponse(q.getQuestions().get(0), new ReponseTexte("ok"));
        return s;
    }

    @Test
    @DisplayName("Nouvelle session : aucun questionnaire répondu")
    void sessionVide() {
        SessionParticipant session = new SessionParticipant();
        assertFalse(session.aRepondu(q1));
        assertEquals(0, session.nombreQuestionnairesRepondus());
        assertSame(q1, modele.demanderQuestionnaire(q1, session));
    }

    @Test
    @DisplayName("Après une soumission valide, le même questionnaire est refusé dans la session")
    void dejaRepondu() {
        SessionParticipant session = new SessionParticipant();
        assertTrue(modele.soumettre(q1, reponse(q1), session).isEmpty());
        assertTrue(session.aRepondu(q1));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> modele.demanderQuestionnaire(q1, session));
        assertEquals(Modele.MESSAGE_DEJA_REPONDU, e.getMessage());
        assertEquals(List.of(Modele.MESSAGE_DEJA_REPONDU), modele.soumettre(q1, reponse(q1), session));
        assertEquals(1, q1.nombreReponses());
    }

    @Test
    @DisplayName("Les autres questionnaires restent accessibles dans la même session")
    void autresQuestionnaires() {
        SessionParticipant session = new SessionParticipant();
        modele.soumettre(q1, reponse(q1), session);
        assertFalse(session.aRepondu(q2));
        assertSame(q2, modele.demanderQuestionnaire(q2, session));
        assertTrue(modele.soumettre(q2, reponse(q2), session).isEmpty());
        assertEquals(2, session.nombreQuestionnairesRepondus());
    }

    @Test
    @DisplayName("Une soumission refusée (obligatoire vide) ne compte pas comme réponse")
    void soumissionRefuseeNeComptePas() {
        SessionParticipant session = new SessionParticipant();
        assertFalse(modele.soumettre(q1, new Soumission(), session).isEmpty());
        assertFalse(session.aRepondu(q1));
        assertSame(q1, modele.demanderQuestionnaire(q1, session));
    }

    @Test
    @DisplayName("Une nouvelle session (nouvelle personne) peut répondre à nouveau")
    void nouvelleSession() {
        modele.soumettre(q1, reponse(q1), new SessionParticipant());
        SessionParticipant suivante = new SessionParticipant();
        assertSame(q1, modele.demanderQuestionnaire(q1, suivante));
        assertTrue(modele.soumettre(q1, reponse(q1), suivante).isEmpty());
        assertEquals(2, q1.nombreReponses());
    }
}
