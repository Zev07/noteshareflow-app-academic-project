package NoteShare.backend.service;

import NoteShare.backend.exception.StorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class StorageService {

    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png");
    private static final long MAX_BYTES = 2L * 1024 * 1024; // 2 MB

    private final Path root;

    public StorageService(@Value("${app.storage.path:./uploads}") String storagePath) {
        this.root = Paths.get(storagePath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível criar diretório de uploads: " + root, e);
        }
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new StorageException("Arquivo vazio");
        }
        String contentType = file.getContentType();
        if (!ALLOWED_TYPES.contains(contentType)) {
            throw new StorageException("Tipo de arquivo não permitido. Use JPEG ou PNG");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new StorageException("Arquivo muito grande. Tamanho máximo: 2 MB");
        }

        String ext = "image/png".equals(contentType) ? ".png" : ".jpg";
        String filename = UUID.randomUUID() + ext;

        try {
            Files.copy(file.getInputStream(), root.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new StorageException("Erro ao salvar o arquivo no servidor");
        }

        return "/uploads/" + filename;
    }
}
