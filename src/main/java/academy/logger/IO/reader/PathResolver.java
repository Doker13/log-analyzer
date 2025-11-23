package academy.logger.IO.reader;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.net.URI;
import java.nio.file.DirectoryStream;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class PathResolver {

    private static final Set<String> ALLOWED_INPUT_EXTENSIONS = Set.of(".txt", ".log");

    public List<ResolvedPath> resolve(@NotNull String input) throws IOException {
        if (isRemote(input)) {
            validateExtension(input);
            return List.of(new ResolvedPath(input, ResolvedPath.Type.REMOTE));
        } else {
            return resolveLocal(input);
        }
    }

    private List<ResolvedPath> resolveLocal(String input) throws IOException {
        validateExtension(input);

        Path root = extractRoot(input);
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + input);

        List<ResolvedPath> results = findMatchingLocalFiles(root, matcher);

        if (results.isEmpty()) {
            Path exactPath = Paths.get(input);
            if (Files.exists(exactPath)) {
                validateExtension(exactPath.toString());
                results.add(new ResolvedPath(exactPath.toString(), ResolvedPath.Type.LOCAL));
            }
        }

        return results;
    }

    private List<ResolvedPath> findMatchingLocalFiles(Path root, PathMatcher matcher) throws IOException {
        List<ResolvedPath> results = new ArrayList<>();

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(root)) {
            for (Path p : stream) {
                if (matcher.matches(p)) {
                    String pathStr = p.toString();
                    results.add(new ResolvedPath(pathStr, ResolvedPath.Type.LOCAL));
                }
            }
        } catch (IOException e) {
            throw new IOException("Failed to access directory: " + root, e);
        }

        return results;
    }

    private Path extractRoot(String input) {
        Path parent = Paths.get(input).getParent();
        return parent == null ? Paths.get("") : parent;
    }

    private boolean isRemote(String input) {
        try {
            URI uri = URI.create(input);
            String scheme = uri.getScheme();
            return scheme != null && (scheme.equals("http") || scheme.equals("https"));
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private void validateExtension(String path) throws IOException {
        String lower = path.toLowerCase();
        boolean hasValidExtension = ALLOWED_INPUT_EXTENSIONS.stream().anyMatch(lower::endsWith);

        if (!hasValidExtension) {
            throw new IOException("Unsupported file format");
        }
    }
}
