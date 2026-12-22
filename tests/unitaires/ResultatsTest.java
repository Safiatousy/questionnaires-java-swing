package unitaires;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import modele.Modele;
import modele.Resultats;
import modele.questionnaire.Proposition;
import modele.questionnaire.Question;
import modele.questionnaire.QuestionChoixMultiple;
import modele.questionnaire.QuestionChoixUnique;
import modele.questionnaire.QuestionOuverte;
import modele.questionnaire.Questionnaire;
import modele.questionnaire.Section;
import modele.reponse.ReponseChoix;
import modele.reponse.ReponseTexte;
import modele.reponse.Soumission;

class ResultatsTest {

    @TempDir
    Path dossier;

    private Modele modele;
    private Questionnaire q;
    private QuestionChoixUnique qualite;
    private QuestionChoixMultiple plats;
    private QuestionOuverte suggestions;

    @BeforeEach
    void init() {
        modele = new Modele(dossier);
        q = modele.creerQuestionnaire("Restauration", "");
        Section repas = modele.ajouterSection("Les repas", q.getRacine());
        Section prix = modele.ajouterSection("Les prix", repas);
        Section remarques = modele.ajouterSection("Remarques", q.getRacine());
        qualite = (QuestionChoixUnique) modele.ajouterQuestion(repas, Question.CHOIX_UNIQUE,
                "Comment jugez-vous la qualité ?", true, List.of("Très bien", "Bien", "Moyen", "Mauvais"));
        plats = (QuestionChoixMultiple) modele.ajouterQuestion(prix, Question.CHOIX_MULTIPLE,
                "Quels plats achetez-vous ?", false, List.of("Plat du jour", "Sandwich", "Salade"));
        suggestions = (QuestionOuverte) modele.ajouterQuestion(remarques, Question.OUVERTE,
                "Vos suggestions", false, List.of());
        modele.ouvrir(q);
    }

    private void repondre(int indexQualite, List<Integer> indexPlats, String texte) {
        Soumission s = new Soumission();
        s.ajouterReponse(qualite, new ReponseChoix(List.of(qualite.getPropositions().get(indexQualite))));
        s.ajouterReponse(plats, new ReponseChoix(indexPlats.stream().map(plats.getPropositions()::get).toList()));
        if (texte != null) {
            s.ajouterReponse(suggestions, new ReponseTexte(texte));
        }
        assertTrue(modele.soumettre(q, s).isEmpty());
    }

    @Test
    @DisplayName("Aucune soumission : 0 réponse, compteurs à 0, aucun texte")
    void sansReponse() {
        Resultats r = modele.calculerResultats(q);
        assertEquals(0, r.getNombreReponses());
        for (Proposition p : qualite.getPropositions()) {
            assertEquals(0, r.getSelections(p));
        }
        assertTrue(r.getTextes(suggestions).isEmpty());
    }

    @Test
    @DisplayName("Nombre de réponses, sélections par proposition et textes")
    void calcul() {
        repondre(1, List.of(0, 1), "Plus d'options végétariennes le midi.");
        repondre(1, List.of(0), "Réduire l'attente à la caisse.");
        repondre(0, List.of(), null);   // pas de plat, pas de texte
        repondre(3, List.of(0, 2), "   "); // texte blanc ignoré

        Resultats r = modele.calculerResultats(q);
        assertEquals(4, r.getNombreReponses());

        List<Proposition> pq = qualite.getPropositions();
        assertEquals(1, r.getSelections(pq.get(0)));
        assertEquals(2, r.getSelections(pq.get(1)));
        assertEquals(0, r.getSelections(pq.get(2)));
        assertEquals(1, r.getSelections(pq.get(3)));

        List<Proposition> pp = plats.getPropositions();
        assertEquals(3, r.getSelections(pp.get(0)));
        assertEquals(1, r.getSelections(pp.get(1)));
        assertEquals(1, r.getSelections(pp.get(2)));

        assertEquals(List.of("Plus d'options végétariennes le midi.", "Réduire l'attente à la caisse."),
                r.getTextes(suggestions));
    }

    @Test
    @DisplayName("compterSelections() renvoie toutes les propositions, dans l'ordre")
    void compterSelections() {
        repondre(2, List.of(), null);
        Map<Proposition, Integer> m = q.compterSelections(qualite);
        assertEquals(qualite.getPropositions(), List.copyOf(m.keySet()));
        assertEquals(List.of(0, 0, 1, 0), List.copyOf(m.values()));
    }

    @Test
    @DisplayName("Les résultats restent consultables après clôture")
    void apresCloture() {
        repondre(0, List.of(1), "ok");
        modele.clore(q);
        assertEquals(1, modele.calculerResultats(q).getNombreReponses());
    }

    @Test
    @DisplayName("Pas de résultats pour un brouillon")
    void brouillon() {
        Questionnaire b = modele.creerQuestionnaire("Brouillon", "");
        assertThrows(IllegalStateException.class, () -> modele.calculerResultats(b));
    }

    @Test
    @DisplayName("Une soumission enregistrée est définitive")
    void soumissionDefinitive() {
        Soumission s = new Soumission();
        s.ajouterReponse(qualite, new ReponseChoix(List.of(qualite.getPropositions().get(0))));
        assertTrue(modele.soumettre(q, s).isEmpty());
        assertTrue(s.estEnregistree());
        assertThrows(IllegalStateException.class,
                () -> s.ajouterReponse(qualite, new ReponseChoix(List.of(qualite.getPropositions().get(1)))));
        assertEquals(1, modele.soumettre(q, s).size()); // re-soumettre la même soumission est refusé
        assertEquals(1, q.nombreReponses());
        assertThrows(UnsupportedOperationException.class, () -> q.getSoumissions().clear());
    }

    @Test
    @DisplayName("Soumission refusée si une question obligatoire est vide")
    void soumissionRefusee() {
        List<String> erreurs = modele.soumettre(q, new Soumission());
        assertEquals(1, erreurs.size());
        assertTrue(erreurs.get(0).contains("Comment jugez-vous la qualité ?"));
        assertEquals(0, q.nombreReponses());
    }
}
