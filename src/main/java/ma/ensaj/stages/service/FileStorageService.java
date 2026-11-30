package ma.ensaj.stages.service;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.UUID;

@Service
public class FileStorageService {

    // Dossier racine des fichiers : gestion-stages/uploads/
    private final Path racine = Paths.get("uploads").toAbsolutePath().normalize();

    /**
     * Enregistre un fichier dans uploads/<sousDossier>/ avec un nom unique.
     * Renvoie son adresse web (ex : /uploads/cv/3f2a....pdf), ou null si aucun fichier n'a été choisi.
     * Exemple : enregistrer(fichier, "cv", ".pdf")
     */
    public String enregistrer(MultipartFile fichier, String sousDossier, String... extensionsAutorisees) {
        if (fichier == null || fichier.isEmpty()) {
            return null;
        }
        String nomOriginal = StringUtils.cleanPath(
                fichier.getOriginalFilename() == null ? "" : fichier.getOriginalFilename());
        String extension = nomOriginal.contains(".")
                ? nomOriginal.substring(nomOriginal.lastIndexOf('.')).toLowerCase()
                : "";

        if (extensionsAutorisees.length > 0 && !Arrays.asList(extensionsAutorisees).contains(extension)) {
            throw new IllegalArgumentException("Format non autorisé (" + extension + "). Formats acceptés : "
                    + String.join(", ", extensionsAutorisees));
        }

        try {
            Path dossier = racine.resolve(sousDossier);
            Files.createDirectories(dossier);
            String nouveauNom = UUID.randomUUID() + extension;
            try (InputStream contenu = fichier.getInputStream()) {
                Files.copy(contenu, dossier.resolve(nouveauNom), StandardCopyOption.REPLACE_EXISTING);
            }
            return "/uploads/" + sousDossier + "/" + nouveauNom;
        } catch (IOException e) {
            throw new IllegalStateException("Impossible d'enregistrer le fichier : " + e.getMessage());
        }
    }
}