package academy.logger.IO.reader;

public record ResolvedPath(String path, String name, Type type) {
    public enum Type {
        LOCAL,
        REMOTE
    }
}
