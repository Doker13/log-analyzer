package academy.logger.dto;

public record ResolvedPath(String path, String name, Type type) {
    public enum Type {
        LOCAL,
        REMOTE
    }
}
