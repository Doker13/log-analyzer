package academy.logger.IO.writer;

import java.io.IOException;

public class FileFormatValidator {

    public void validate(String path) throws IOException {
        if (!(path.endsWith(".json") || path.endsWith(".md") || path.endsWith(".ad"))) {
            throw new IOException("Unsupported file format: " + path);
        }
    }
}
