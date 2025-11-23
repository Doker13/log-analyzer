package academy.logger.IO.reader;

import org.jetbrains.annotations.NotNull;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class FileReaderService {

    private final PathResolver pathResolver = new PathResolver();;
    private final FileContentReader localReader = new LocalFileReader();
    private final FileContentReader remoteReader = new RemoteFileReader();

    public Map<String, List<String>> read(@NotNull String paths) throws IOException {
        List<ResolvedPath> resolved = null;
        try {
            resolved = pathResolver.resolve(paths);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error resolving path " + paths + ": " + e.getMessage());
        }
        if (resolved.isEmpty()) {
            throw new FileNotFoundException("No files was found on path " + paths);
        }

        ResolvedPath rp = resolved.getFirst();

        try {
            if (rp.type() == ResolvedPath.Type.REMOTE) {
                return remoteReader.read(resolved);
            } else {
                return localReader.read(resolved);
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Error reading file: " + e.getMessage());
        }
    }
}
