package academy.logger.IO;

public record ResolvedPath(String path, Type type) {
    public enum Type {
        LOCAL,
        REMOTE
    }
}
