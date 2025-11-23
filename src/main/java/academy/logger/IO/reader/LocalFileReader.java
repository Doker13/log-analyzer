package academy.logger.IO.reader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LocalFileReader implements FileContentReader {

    public Map<String, List<String>> read(List<ResolvedPath> resolved) throws IOException {
        Map<String, List<String>> result = new HashMap<>();

        for (ResolvedPath rp : resolved) {

            Path filePath = Path.of(rp.path());

            if (!Files.exists(filePath)) {
                throw new IOException("Local file not found: " + filePath);
            }

            List<String> lines = Files.readAllLines(filePath);
            result.put(filePath.getFileName().toString(), lines);
        }

        return result;
    }
}
