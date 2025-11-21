package academy.logger.IO.reader;

import java.io.IOException;
import java.util.List;

public interface FileContentReader {
    List<String> read(String path) throws IOException;
}
