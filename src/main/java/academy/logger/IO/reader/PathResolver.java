package academy.logger.IO.reader;

import java.io.IOException;
import java.net.URI;
import java.nio.file.DirectoryStream;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import academy.logger.dto.ResolvedPath;
import org.jetbrains.annotations.NotNull;

public class PathResolver {

    private static final Set<String> ALLOWED_INPUT_EXTENSIONS = Set.of(".txt", ".log");

    public List<ResolvedPath> resolve(@NotNull List<String> files) throws IOException {
        List<ResolvedPath> resolvedPaths = new ArrayList<>();
        for (String file : files) {
            if (isRemote(file)) {
                validateExtension(file);
                resolvedPaths.add(new ResolvedPath(file, extractNameFromRemote(file), ResolvedPath.Type.REMOTE));
            } else {
                resolvedPaths.addAll(resolveLocal(file));
            }
        }

        return resolvedPaths;
    }

    private List<ResolvedPath> resolveLocal(String input) throws IOException {
        validateExtension(input);

        Path root = extractRoot(input);
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + input);

        List<ResolvedPath> results = findMatchingLocalFiles(root, matcher);

        if (results.isEmpty()) {
            Path exactPath = Path.of(input);
            if (Files.exists(exactPath)) {
                validateExtension(exactPath.toString());
                results.add(new ResolvedPath(
                        exactPath.toString(),
                        Objects.requireNonNull(exactPath.getFileName()).toString(),
                        ResolvedPath.Type.LOCAL));
            }
        }

        return results;
    }

    private List<ResolvedPath> findMatchingLocalFiles(Path root, PathMatcher matcher) throws IOException {
        List<ResolvedPath> results = new ArrayList<>();

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(root)) {
            for (Path p : stream) {
                if (matcher.matches(p)) {
                    results.add(new ResolvedPath(
                            p.toString(),
                            Objects.requireNonNull(p.getFileName()).toString(),
                            ResolvedPath.Type.LOCAL));
                }
            }
        } catch (IOException e) {
            throw new IOException("Failed to access directory: " + root, e);
        }

        return results;
    }

    private Path extractRoot(String input) {
        Path parent = Path.of(input).getParent();
        return parent != null ? parent : Path.of("");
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

    private String extractNameFromRemote(String remote) {
        try {
            URI uri = URI.create(remote);
            String path = uri.getPath();
            if (path == null || path.isEmpty()) return remote;
            int lastSlash = path.lastIndexOf('/');
            if (lastSlash >= 0 && lastSlash < path.length() - 1) {
                return path.substring(lastSlash + 1);
            }
            return path;
        } catch (Exception e) {
            int idx = remote.lastIndexOf('/');
            return idx >= 0 ? remote.substring(idx + 1) : remote;
        }
    }
}
