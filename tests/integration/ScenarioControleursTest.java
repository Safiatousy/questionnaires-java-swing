package integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import controleur.ControleurAccueil;
import controleur.ControleurConnexion;
import controleur.ControleurEnqueteur;
import controleur.ControleurParticipant;
import controleur.ControleurResultats;
import modele.Modele;
import modele.Resultats;
import modele.questionnaire.EtatQuestionnaire;
import modele.questionnaire.Question;
import modele.questionnaire.QuestionChoixUnique;
import modele.questionnaire.QuestionOuverte;
import modele.questionnaire.Questionnaire;
import modele.questionnaire.Section;
import modele.reponse.ReponseChoix;
import modele.reponse.ReponseTexte;
import vue.Navigation;
import vue.VueAccueil;
import vue.VueConnexion;
import vue.VueEnqueteur;
import vue.VueParticipant;
import vue.VueResultats;

/**
 * Scénarios complets passant par les contrôleurs (sans fenêtre : mode headless,
 * la navigation est simulée). On vérifie l'effet sur le modèle et l'écran demandé,
 * pas l'affichage Swing.
 */
class ScenarioControleursTest {

    /** Navigation factice : mémorise le dernier écran demandé. */
    static final class NavigationFactice implements Navigation {
        String ecran;

        @Override
        public void afficherEcran(String nom) {
            ecran = nom;
        }
    }

    @TempDir
    Path dossier;

    private Modele modele;
    private NavigationFactice nav;
    private VueConnexion vueConnexion;
    private VueEnqueteur vueEnqueteur;
    private VueParticipant vueParticipant;
    private ControleurAccueil cAccueil;
    private ControleurConnexion cConnexion;
    private ControleurEnqueteur cEnqueteur;
    private ControleurParticipant cParticipant;
    private ControleurResultats cResultats;

    @BeforeEach
    void assembler() {
        modele = new Modele(dossier);
        nav = new NavigationFactice();
        vueConnexion = new VueConnexion();
        vueEnqueteur = new VueEnqueteur();
        vueParticipant = new VueParticipant();
        cResultats = new ControleurResultats(modele, new VueResultats(), nav);
        cEnqueteur = new ControleurEnqueteur(modele, vueEnqueteur, nav, cResultats);
        cConnexion = new ControleurConnexion(modele, vueConnexion, nav, cEnqueteur);
        cParticipant = new ControleurParticipant(modele, vueParticipant, nav);
        cAccueil = new ControleurAccueil(modele, new VueAccueil(), nav, cConnexion, cParticipant);
    }

    @Test
    @DisplayName("Accès enquêteur : code demandé à chaque entrée, mauvais code refusé, bon code accepté")
    void connexion() {
        cAccueil.choisirEnqueteur();
        assertEquals(Navigation.CONNEXION, nav.ecran);

        cConnexion.valider("mauvais");
        assertEquals(Navigation.CONNEXION, nav.ecran);
        assertFalse(vueConnexion.getMessageErreur().isEmpty());

        cConnexion.valider("");
        assertEquals(Navigation.CONNEXION, nav.ecran);

        cConnexion.valider("Ut2j_2026");
        assertEquals(Navigation.ENQUETEUR, nav.ecran);
        assertTrue(vueConnexion.getMessageErreur().isEmpty());

        cEnqueteur.seDeconnecter();
        assertEquals(Navigation.ACCUEIL, nav.ecran);
        cAccueil.choisirEnqueteur(); // nouvelle entrée : retour à l'écran de code
        assertEquals(Navigation.CONNEXION, nav.ecran);
    }

    @Test
    @DisplayName("Enquêteur : création refusée sans titre, puis construction, ouverture, clôture, suppression")
    void enqueteur() {
        cEnqueteur.creerQuestionnaire("  ", "desc");
        assertTrue(modele.getQuestionnaires().isEmpty());
        assertFalse(vueEnqueteur.getMessageErreur().isEmpty());

        cEnqueteur.creerQuestionnaire("Vie étudiante", "desc");
        Questionnaire q = cEnqueteur.getQuestionnaireCourant();
        assertNotNull(q);
        assertEquals(EtatQuestionnaire.BROUILLON, q.getEtat());

        cEnqueteur.ajouterSection("Logement", q.getRacine());
        Section logement = (Section) q.getRacine().getEnfants().get(0);
        cEnqueteur.ajouterSection("Transports", logement);
        assertEquals(1, logement.getEnfants().size());

        // Question à choix avec une seule proposition : refusée par le modèle, erreur affichée
        cEnqueteur.ajouterQuestion(logement, Question.CHOIX_UNIQUE, "Où habitez-vous ?", true, List.of("Seule"));
        assertEquals(0, q.getRacine().compterQuestions());
        assertTrue(vueEnqueteur.getMessageErreur().contains("2 propositions"));

        cEnqueteur.ajouterQuestion(logement, Question.CHOIX_UNIQUE, "Où habitez-vous ?", true,
                List.of("Résidence", "Famille"));
        cEnqueteur.ajouterQuestion(logement, Question.OUVERTE, "Commentaire", false, List.of());
        assertEquals(2, q.getRacine().compterQuestions());

        Question commentaire = q.getQuestions().get(1);
        cEnqueteur.deplacer(commentaire, 0);
        assertSame(commentaire, logement.getEnfants().get(0));
        cEnqueteur.retirer(commentaire);
        assertEquals(1, q.getRacine().compterQuestions());

        cEnqueteur.ouvrirDepuisEditeur("Vie étudiante sur le campus", "Nouvelle description");
        assertEquals(EtatQuestionnaire.OUVERT, q.getEtat());
        assertEquals("Vie étudiante sur le campus", q.getTitre());
        assertEquals(Navigation.ENQUETEUR, nav.ecran);

        // Hors brouillon : la structure est figée (refus du modèle)
        cEnqueteur.ajouterSection("Interdite", q.getRacine());
        assertEquals(1, q.getRacine().getEnfants().size());

        cEnqueteur.clore(q);
        assertEquals(EtatQuestionnaire.CLOTURE, q.getEtat());
        cEnqueteur.rouvrir(q);
        assertEquals(EtatQuestionnaire.OUVERT, q.getEtat());

        Path fichier = modele.getDepot().fichier(q);
        assertTrue(Files.exists(fichier));
        cEnqueteur.supprimer(q);
        assertTrue(modele.getQuestionnaires().isEmpty());
        assertFalse(Files.exists(fichier));
    }

    @Test
    @DisplayName("Participant : une seule réponse par questionnaire jusqu'au retour à l'accueil")
    void uneReponseParSession() {
        Questionnaire a = modele.creerQuestionnaire("A", "");
        modele.ajouterQuestion(a.getRacine(), Question.OUVERTE, "Avis A", true, List.of());
        modele.ouvrir(a);
        Questionnaire b = modele.creerQuestionnaire("B", "");
        modele.ajouterQuestion(b.getRacine(), Question.OUVERTE, "Avis B", true, List.of());
        modele.ouvrir(b);

        // Première personne
        cAccueil.choisirParticipant();
        cParticipant.demanderQuestionnaire(a);
        cParticipant.enregistrerReponse(a.getQuestions().get(0), new ReponseTexte("oui"));
        cParticipant.soumettre();
        assertEquals(1, a.nombreReponses());

        // Retour à la liste : A n'est plus accessible, B l'est toujours
        cParticipant.afficherListe();
        cParticipant.demanderQuestionnaire(a);
        assertNull(cParticipant.getQuestionnaireCourant());
        assertEquals(Modele.MESSAGE_DEJA_REPONDU, vueParticipant.getMessageListe());
        cParticipant.demanderQuestionnaire(b);
        assertSame(b, cParticipant.getQuestionnaireCourant());
        cParticipant.quitter();

        // Retour à l'accueil = nouvelle personne : A redevient accessible
        cParticipant.retourAccueil();
        assertEquals(Navigation.ACCUEIL, nav.ecran);
        cAccueil.choisirParticipant();
        cParticipant.demanderQuestionnaire(a);
        assertSame(a, cParticipant.getQuestionnaireCourant());
        cParticipant.enregistrerReponse(a.getQuestions().get(0), new ReponseTexte("non"));
        cParticipant.soumettre();
        assertEquals(2, a.nombreReponses());
    }

    @Test
    @DisplayName("Ouvrir un questionnaire vide est refusé")
    void ouvrirVide() {
        cEnqueteur.creerQuestionnaire("Vide", "");
        Questionnaire q = cEnqueteur.getQuestionnaireCourant();
        cEnqueteur.ouvrir(q);
        assertEquals(EtatQuestionnaire.BROUILLON, q.getEtat());
        assertTrue(vueEnqueteur.getMessageErreur().contains("au moins une question"));
    }

    @Test
    @DisplayName("Participant : répondre, soumission refusée puis acceptée, résultats, questionnaire clos refusé")
    void participantEtResultats() {
        // Préparation par l'enquêteur
        cEnqueteur.creerQuestionnaire("Restauration", "");
        Questionnaire q = cEnqueteur.getQuestionnaireCourant();
        cEnqueteur.ajouterSection("Les repas", q.getRacine());
        Section repas = (Section) q.getRacine().getEnfants().get(0);
        cEnqueteur.ajouterQuestion(repas, Question.CHOIX_UNIQUE, "Qualité ?", true, List.of("Bien", "Moyen"));
        cEnqueteur.ajouterQuestion(repas, Question.OUVERTE, "Suggestions", false, List.of());
        QuestionChoixUnique qualite = (QuestionChoixUnique) q.getQuestions().get(0);
        QuestionOuverte sugg = (QuestionOuverte) q.getQuestions().get(1);

        // Brouillon : invisible et résultats refusés
        cAccueil.choisirParticipant();
        assertEquals(Navigation.PARTICIPANT, nav.ecran);
        assertTrue(modele.getQuestionnairesVisibles().isEmpty());
        assertNull(cResultats.consulterResultats(q));

        cEnqueteur.ouvrir(q);

        // Participant
        cParticipant.afficherListe();
        cParticipant.demanderQuestionnaire(q);
        assertSame(q, cParticipant.getQuestionnaireCourant());
        assertNotNull(cParticipant.getSoumissionCourante());

        cParticipant.enregistrerReponse(sugg, new ReponseTexte("Plus de choix"));
        cParticipant.soumettre();               // obligatoire manquante : refus
        assertEquals(0, q.nombreReponses());
        assertTrue(vueParticipant.getMessageErreurs().contains("Qualité ?"));

        cParticipant.enregistrerReponse(qualite, new ReponseChoix(List.of(qualite.getPropositions().get(0))));
        cParticipant.soumettre();               // valide : enregistrée
        assertEquals(1, q.nombreReponses());
        assertNull(cParticipant.getSoumissionCourante());

        // Abandon : rien n'est enregistré
        cParticipant.demanderQuestionnaire(q);
        cParticipant.enregistrerReponse(qualite, new ReponseChoix(List.of(qualite.getPropositions().get(1))));
        cParticipant.quitter();
        assertEquals(1, q.nombreReponses());

        // Résultats
        Resultats r = cResultats.consulterResultats(q);
        assertEquals(Navigation.RESULTATS, nav.ecran);
        assertEquals(1, r.getNombreReponses());
        assertEquals(1, r.getSelections(qualite.getPropositions().get(0)));
        assertEquals(List.of("Plus de choix"), r.getTextes(sugg));
        cResultats.retour();
        assertEquals(Navigation.ENQUETEUR, nav.ecran);

        // Clos : demande refusée
        cEnqueteur.clore(q);
        cParticipant.demanderQuestionnaire(q);
        assertNull(cParticipant.getQuestionnaireCourant());
        assertEquals(List.of(q), modele.getQuestionnairesVisibles());
    }
}
