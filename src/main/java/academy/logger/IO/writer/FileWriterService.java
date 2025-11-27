package academy.logger.IO.writer;

import java.io.IOException;

public class FileWriterService {

    private final FileFormatValidator fileFormatValidator = new FileFormatValidator();
    private final FileWriter fileWriter = new LocalFileWriter();

    public void write(String str, String path, FormatType fileFormat) throws IOException {
        fileFormatValidator.validate(path, fileFormat);

        try {
            fileWriter.write(str, path);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Error saving to file: " + e.getMessage());
        } catch (Exception e) {
            throw new IOException("Error saving to file: " + e.getMessage());
        }
    }
}
