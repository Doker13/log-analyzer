package academy.logger.IO.writer;

import java.io.IOException;

public interface FileWriter {
    void write(String text, String path) throws IOException;
}
