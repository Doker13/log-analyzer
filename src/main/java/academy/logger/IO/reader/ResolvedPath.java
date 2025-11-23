package academy.logger.IO.reader;

public record ResolvedPath(String path, Type type) {
    public enum Type {
        LOCAL,
        REMOTE
    }
}
