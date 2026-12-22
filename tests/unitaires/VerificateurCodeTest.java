package unitaires;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import modele.VerificateurCode;

class VerificateurCodeTest {

    /** Le code n'apparaît qu'ici, dans les tests, jamais dans le code source de l'application. */
    private static final String BON_CODE = "Ut2j_2026";

    private final VerificateurCode verificateur = new VerificateurCode();

    @Test
    @DisplayName("Le bon code est accepté")
    void bonCodeAccepte() {
        assertTrue(verificateur.verifier(BON_CODE));
    }

    @Test
    @DisplayName("Un mauvais code est refusé")
    void mauvaisCodeRefuse() {
        assertFalse(verificateur.verifier("0110"));
        assertFalse(verificateur.verifier("ut2j_2026"));      // casse différente
        assertFalse(verificateur.verifier(BON_CODE + " "));   // espace en trop
        assertFalse(verificateur.verifier("Ut2j_202"));       // préfixe
    }

    @Test
    @DisplayName("Un code vide ou absent est refusé")
    void codeVideRefuse() {
        assertFalse(verificateur.verifier(""));
        assertFalse(verificateur.verifier(null));
    }

    @Test
    @DisplayName("L'empreinte stockée est différente du code en clair")
    void empreinteDifferenteDuCode() {
        String empreinte = verificateur.getEmpreinteStockee();
        assertNotEquals(BON_CODE, empreinte);
        assertFalse(empreinte.contains(BON_CODE));
        assertEquals(44, empreinte.length()); // 32 octets SHA-256 en Base64
    }

    @Test
    @DisplayName("Le sel change l'empreinte : même code, sels différents => empreintes différentes")
    void selModifieEmpreinte() {
        String e1 = VerificateurCode.calculerEmpreinte("AAAAAAAAAAAAAAAAAAAAAA==", BON_CODE);
        String e2 = VerificateurCode.calculerEmpreinte("AQEBAQEBAQEBAQEBAQEBAQ==", BON_CODE);
        assertNotEquals(e1, e2);
    }

    @Test
    @DisplayName("Changement de code via le constructeur paramétré")
    void autreCode() {
        String sel = "AAAAAAAAAAAAAAAAAAAAAA==";
        VerificateurCode autre = new VerificateurCode(sel, VerificateurCode.calculerEmpreinte(sel, "nouveau"));
        assertTrue(autre.verifier("nouveau"));
        assertFalse(autre.verifier(BON_CODE));
    }

    @Test
    @DisplayName("Le code en clair n'apparaît dans aucun fichier source de src/")
    void codeAbsentDesSources() throws Exception {
        try (Stream<Path> fichiers = Files.walk(Path.of("src"))) {
            fichiers.filter(p -> p.toString().endsWith(".java")).forEach(p -> {
                try {
                    assertFalse(Files.readString(p).contains(BON_CODE), "Code en clair trouvé dans " + p);
                } catch (java.io.IOException e) {
                    throw new java.io.UncheckedIOException(e);
                }
            });
        }
    }
}
