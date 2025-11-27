package academy.logger.IO.reader;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import academy.logger.dto.ResolvedPath;
import org.jetbrains.annotations.NotNull;

public class FileReaderService {

    private final PathResolver pathResolver = new PathResolver();
    private final FileContentReader localReader = new LocalFileReader();
    private final FileContentReader remoteReader = new RemoteFileReader();

    public Map<String, Stream<String>> read(@NotNull List<String> paths) throws IOException {
        List<ResolvedPath> resolvedPaths;
        try {
            resolvedPaths = pathResolver.resolve(paths);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error resolving path: " + e.getMessage());
        }
        if (resolvedPaths.isEmpty()) {
            throw new FileNotFoundException("No files was found");
        }

        Map<String, Stream<String>> result = new HashMap<>();
        for (ResolvedPath resolvedPath : resolvedPaths) {
            try {
                if (resolvedPath.type() == ResolvedPath.Type.REMOTE) {
                    result.put(resolvedPath.name(), remoteReader.read(resolvedPath.path()));
                } else {
                    result.put(resolvedPath.name(), localReader.read(resolvedPath.path()));
                }
            } catch (IOException e) {
                throw new IllegalArgumentException("Error reading file: " + e.getMessage());
            }
        }

        return result;
    }
}
