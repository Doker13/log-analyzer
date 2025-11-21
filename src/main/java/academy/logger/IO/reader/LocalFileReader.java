package academy.logger.IO.reader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class LocalFileReader implements FileContentReader {

    public List<String> read(String path) throws IOException {
        if (!Files.exists(Path.of(path))) {
            throw new IOException("Local file not found: " + path);
        }
        return Files.readAllLines(Path.of(path));
    }
}
