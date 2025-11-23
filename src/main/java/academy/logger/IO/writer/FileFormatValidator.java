package academy.logger.IO.writer;

public class FileFormatValidator {

    public void validate(String path, FormatType format) {
        if (!path.endsWith(format.getExtension())) {
            throw new IllegalArgumentException(
                "Unsupported file format: " + path + " for " + format
            );
        }
    }
}
