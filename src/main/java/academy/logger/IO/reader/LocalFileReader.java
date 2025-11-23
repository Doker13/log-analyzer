package academy.logger.IO.reader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class LocalFileReader implements FileContentReader {

    public Map<String, List<String>> read(List<ResolvedPath> resolved) throws IOException {
        Objects.requireNonNull(resolved, "resolved list must not be null");

        Map<String, List<String>> result = new HashMap<>();

        for (ResolvedPath rp : resolved) {
            Objects.requireNonNull(rp, "ResolvedPath element must not be null");

            String pathString = rp.path();
            if (pathString == null) {
                throw new IOException("ResolvedPath.path() returned null");
            }

            Path filePath = Path.of(pathString);
            Path fileNamePath = filePath.getFileName();
            if (fileNamePath == null) {
                throw new IOException("Unable to resolve file name for path: " + pathString);
            }

            if (!Files.exists(filePath)) {
                throw new IOException("Local file not found: " + filePath);
            }

            List<String> lines = Files.readAllLines(filePath);
            String fileName = fileNamePath.toString();
            result.put(fileName, lines);
        }

        return result;
    }
}
