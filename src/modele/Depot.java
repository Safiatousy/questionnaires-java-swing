package modele;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import modele.questionnaire.Questionnaire;

/**
 * Persistance par sérialisation Java : un fichier par questionnaire
 * (structure + soumissions), nommé &lt;id&gt;.ser, dans un dossier donné.
 */
public class Depot {

    private static final String EXTENSION = ".ser";

    private final Path dossier;

    public Depot(Path dossier) {
        this.dossier = dossier;
    }

    public Path getDossier() {
        return dossier;
    }

    public Path fichier(Questionnaire q) {
        return dossier.resolve(q.getId() + EXTENSION);
    }

    /** Écrit le questionnaire (écriture dans un fichier temporaire puis remplacement). */
    public void sauvegarder(Questionnaire q) {
        try {
            Files.createDirectories(dossier);
            Path cible = fichier(q);
            Path temp = dossier.resolve(q.getId() + ".tmp");
            try (OutputStream out = Files.newOutputStream(temp);
                 ObjectOutputStream oos = new ObjectOutputStream(out)) {
                oos.writeObject(q);
            }
            Files.move(temp, cible, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Échec de la sauvegarde de « " + q.getTitre() + " »", e);
        }
    }

    public void supprimer(Questionnaire q) {
        try {
            Files.deleteIfExists(fichier(q));
        } catch (IOException e) {
            throw new UncheckedIOException("Échec de la suppression de « " + q.getTitre() + " »", e);
        }
    }

    /** Relit tous les questionnaires du dossier. Les fichiers illisibles sont ignorés (signalés sur stderr). */
    public List<Questionnaire> chargerTout() {
        List<Questionnaire> resultat = new ArrayList<>();
        if (!Files.isDirectory(dossier)) {
            return resultat;
        }
        try (DirectoryStream<Path> fichiers = Files.newDirectoryStream(dossier, "*" + EXTENSION)) {
            for (Path f : fichiers) {
                try (InputStream in = Files.newInputStream(f);
                     ObjectInputStream ois = new ObjectInputStream(in)) {
                    resultat.add((Questionnaire) ois.readObject());
                } catch (IOException | ClassNotFoundException | ClassCastException e) {
                    System.err.println("Fichier ignoré (illisible) : " + f + " — " + e);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Lecture du dossier impossible : " + dossier, e);
        }
        return resultat;
    }
}
