package academy.logger.io.writer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class LocalFileWriter implements FileWriter {

    @Override
    public void write(String text, String path) throws IOException {
        Path filePath = Path.of(path);

        if (Files.exists(filePath)) {
            throw new IllegalArgumentException("File already exists");
        }

        Files.writeString(filePath, text, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
    }
}
