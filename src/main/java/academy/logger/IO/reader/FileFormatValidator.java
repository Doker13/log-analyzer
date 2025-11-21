package academy.logger.IO.reader;

import java.io.IOException;

public class FileFormatValidator {

    public void validate(String path) throws IOException {
        if (!(path.endsWith(".txt") || path.endsWith(".log"))) {
            throw new IOException("Unsupported file format: " + path);
        }
    }
}
