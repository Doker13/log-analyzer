package academy.logger.io.writer;

public enum FormatType {
    JSON(".json"),
    MARKDOWN(".md"),
    ASCII_DOC(".ad");

    private final String extension;

    FormatType(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }
}
