package academy.logger.IO.writer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class LocalFileWriter implements FileWriter {

    public void write(String text, String path) throws IOException {
        Path filePath = Path.of(path);

        Files.writeString(filePath, text, StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING);
    }
}
