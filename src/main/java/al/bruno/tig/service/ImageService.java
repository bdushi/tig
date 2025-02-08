package al.bruno.tig.service;

import al.bruno.tig.ImageServiceFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.*;
import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * <p>
 * https://www.baeldung.com/java-copy-file
 * https://www.baeldung.com/java-file-directory-exists
 * https://www.baeldung.com/java-delete-directory
 * https://www.baeldung.com/java-list-directory-files
 * </p>
 */

public class ImageService {
    private final ImageServiceFactory imageServiceFactory;

    @Autowired
    public ImageService(final ImageServiceFactory imageServiceFactory) {
        this.imageServiceFactory = imageServiceFactory;
    }

    public void upload(MultipartFile file, String name, String index) {
        Path directory = Path.of("%s/%s/%s_%s".formatted(imageServiceFactory.getDirectory(), name, name, index));
        try {
            if (Files.notExists(directory.getParent())) {
                Files.createDirectories(directory.getParent());
            }
            Files.copy(
                    file.getInputStream(),
                    Path.of("%s/%s/%s_%s".formatted(imageServiceFactory.getDirectory(), name, name, index)),
                    StandardCopyOption.REPLACE_EXISTING
            );
        } catch (Exception ex) {
            if (ex instanceof FileAlreadyExistsException) {
                "File with given name %s_%s Already Exists".formatted(name, index);
            }
        }
    }

    public void images(String path, String name) {
        try {
            Files.readAllBytes(
                    Path
                            .of(
                                    "%s/%s/%s".formatted(imageServiceFactory.getDirectory(), path, name)
                            )
            );
        } catch (Exception ex) {
            if (ex instanceof NoSuchFileException) {
                "File with given name %s Not Founded".formatted(name);
            }
        }
    }

    /**
     * https://www.baeldung.com/java-delete-directory
     */
    public void delete(String name) {
        try (Stream<Path> stream =
                     Files
                             .walk(
                                     Path.of(
                                             "%s/%s/"
                                                     .formatted(
                                                             imageServiceFactory
                                                                     .getDirectory(),
                                                             name
                                                     )
                                     )
                             )
        ) {
            stream
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        } catch (Exception ex) {
            if (ex instanceof NoSuchFileException) {
                "Folder with given name %s Not Founded".formatted(name);
            }
        }
    }

    public void resources(String name) {
        try (Stream<Path> stream = Files.list(Path.of(
                "%s/%s/"
                        .formatted(
                                imageServiceFactory
                                        .getDirectory(),
                                name
                        )
        ))) {
            stream.filter(file -> !Files.isDirectory(file))
                    .map(Path::getFileName)
                    .map(Path::toString)
                    .collect(Collectors.toSet());
        } catch (Exception e) {
            if (e instanceof NoSuchFileException) {
                "Folder with given name %s Not Founded".formatted(name);
            }
        }
    }
}
