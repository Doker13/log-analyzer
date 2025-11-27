package academy.logger.io.writer;

import java.io.IOException;

public interface FileWriter {
    void write(String text, String path) throws IOException;
}
