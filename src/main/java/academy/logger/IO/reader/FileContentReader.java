package academy.logger.IO.reader;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface FileContentReader {
    Map<String, List<String>> read(List<ResolvedPath> resolved) throws IOException;
}
