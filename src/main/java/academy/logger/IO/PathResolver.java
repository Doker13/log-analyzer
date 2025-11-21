package academy.logger.IO;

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

public class PathResolver {

    public List<ResolvedPath> resolve(@NotNull String input) throws IOException {
        if (isRemote(input)) {
            return List.of(new ResolvedPath(input, ResolvedPath.Type.REMOTE));
        } else {
            return resolveLocal(input);
        }
    }

    public ResolvedPath resolveForSave(@NotNull String input) throws IOException {

        if (input.contains("*") || input.contains("?") || input.contains("[") || input.contains("]")) {
            throw new IOException("Save path cannot be a glob pattern: " + input);
        } else if (isRemote(input)) {
            return new ResolvedPath(input, ResolvedPath.Type.REMOTE);
        }

        Path path = Paths.get(input);
        if (Files.exists(path)) {
            throw new IOException("File already exists: " + path);
        } else {
            return new ResolvedPath(path.toString(), ResolvedPath.Type.LOCAL);
        }
    }

    private List<ResolvedPath> resolveLocal(String input) throws IOException {
        Path root = extractRoot(input);
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + input);

        List<ResolvedPath> results = findMatchingLocalFiles(root, matcher);

        if (results.isEmpty() && Files.exists(Paths.get(input))) {
            results.add(createLocal(input));
        }

        return results;
    }

    private List<ResolvedPath> findMatchingLocalFiles(Path root, PathMatcher matcher) throws IOException {
        List<ResolvedPath> results = new ArrayList<>();

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(root)) {
            for (Path p : stream) {
                if (matcher.matches(p)) {
                    results.add(createLocal(p.toString()));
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

    private ResolvedPath createLocal(String path) {
        return new ResolvedPath(path, ResolvedPath.Type.LOCAL);
    }

    private boolean isRemote(String input) {
        try {
            URI uri = URI.create(input);
            String scheme = uri.getScheme();
            return scheme != null && (scheme.equals("http") || scheme.equals("https"));
        } catch (IllegalArgumentException _) {
            return false;
        }
    }
}
