package academy.logger.IO.reader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.stream.Stream;

public class LocalFileReader implements FileContentReader {

    @Override
    public Stream<String> read(String path) throws IOException {
        Objects.requireNonNull(path, "path must not be null");

        Path filePath = Path.of(path);

        if (!Files.exists(filePath)) {
            throw new IllegalArgumentException("File not found: " + filePath.toAbsolutePath());
        }

        if (!Files.isRegularFile(filePath)) {
            throw new IllegalArgumentException("Not a regular file: " + filePath.toAbsolutePath());
        }

        return Files.lines(filePath);
    }
}
