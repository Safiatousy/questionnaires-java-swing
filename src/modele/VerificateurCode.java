package modele;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * Vérification du code d'accès enquêteur.
 *
 * Le code n'est jamais stocké en clair : seule son empreinte SHA-256(sel || code),
 * calculée une fois, est conservée (encodée en Base64). À la saisie, le code entré
 * est haché avec le même sel puis les deux empreintes sont comparées en temps constant.
 *
 * Pour changer de code : générer un nouveau sel aléatoire, calculer
 * calculerEmpreinte(sel, nouveauCode) et remplacer les deux constantes ci-dessous
 * (ou utiliser le constructeur paramétré).
 */
public class VerificateurCode {

    private static final String ALGORITHME = "SHA-256";

    /** Sel aléatoire (16 octets, Base64). */
    private static final String SEL = "1ZUqZ/dQByZNy33x3T5gng==";

    /** Empreinte SHA-256(sel || code), Base64. */
    private static final String EMPREINTE = "pZXDkIs4Pa7JXI72FYZIjpBsqrbP7g+YunXeQ9zBxV4=";

    private final byte[] sel;
    private final byte[] empreinte;

    public VerificateurCode() {
        this(SEL, EMPREINTE);
    }

    public VerificateurCode(String selBase64, String empreinteBase64) {
        this.sel = Base64.getDecoder().decode(selBase64);
        this.empreinte = Base64.getDecoder().decode(empreinteBase64);
    }

    /** Vrai si le code saisi correspond au code d'accès. Un code null ou vide est refusé. */
    public boolean verifier(String codeSaisi) {
        if (codeSaisi == null || codeSaisi.isEmpty()) {
            return false;
        }
        return MessageDigest.isEqual(empreinte, hacher(sel, codeSaisi));
    }

    /** Empreinte stockée (Base64), exposée pour contrôle. */
    public String getEmpreinteStockee() {
        return Base64.getEncoder().encodeToString(empreinte);
    }

    /** Calcule l'empreinte Base64 de SHA-256(sel || code). */
    public static String calculerEmpreinte(String selBase64, String code) {
        byte[] sel = Base64.getDecoder().decode(selBase64);
        return Base64.getEncoder().encodeToString(hacher(sel, code));
    }

    private static byte[] hacher(byte[] sel, String code) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHME);
            md.update(sel);
            md.update(code.getBytes(StandardCharsets.UTF_8));
            return md.digest();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(ALGORITHME + " indisponible", e);
        }
    }
}
