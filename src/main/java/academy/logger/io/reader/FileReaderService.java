package academy.logger.io.reader;

import academy.logger.dto.ResolvedPath;
import academy.logger.exception.InternalErrorException;
import academy.logger.exception.UserInputException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.jetbrains.annotations.NotNull;

public class FileReaderService {

    private final PathResolver pathResolver = new PathResolver();
    private final FileContentReader localReader = new LocalFileReader();
    private final FileContentReader remoteReader = new RemoteFileReader();

    public Map<String, Stream<String>> read(@NotNull List<String> paths) {
        List<ResolvedPath> resolvedPaths;
        try {
            resolvedPaths = pathResolver.resolve(paths);
        } catch (IllegalArgumentException e) {
            throw new UserInputException("Error resolving path: " + e.getMessage());
        } catch (Exception e) {
            throw new InternalErrorException("Error resolving path: " + e.getMessage(), e);
        }

        if (resolvedPaths.isEmpty()) {
            throw new UserInputException("No files found");
        }

        Map<String, Stream<String>> result = new HashMap<>();
        for (ResolvedPath resolvedPath : resolvedPaths) {
            try {
                if (resolvedPath.type() == ResolvedPath.Type.REMOTE) {
                    result.put(resolvedPath.name(), remoteReader.read(resolvedPath.path()));
                } else {
                    result.put(resolvedPath.name(), localReader.read(resolvedPath.path()));
                }
            } catch (IllegalArgumentException e) {
                throw new UserInputException("Error reading file: " + e.getMessage());
            } catch (Exception e) {
                throw new InternalErrorException("Error reading file: " + e.getMessage(), e);
            }
        }

        return result;
    }
}
