package academy.logger.io.reader;

import java.io.IOException;
import java.util.stream.Stream;

public interface FileContentReader {
    Stream<String> read(String path) throws IOException;
}
