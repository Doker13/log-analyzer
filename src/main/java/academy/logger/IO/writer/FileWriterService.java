package academy.logger.IO.writer;

import academy.logger.exception.InternalErrorException;
import academy.logger.exception.UserInputException;

public class FileWriterService {

    private final FileFormatValidator fileFormatValidator = new FileFormatValidator();
    private final FileWriter fileWriter = new LocalFileWriter();

    public void write(String str, String path, FormatType fileFormat) {
        try {
            fileFormatValidator.validate(path, fileFormat);
            fileWriter.write(str, path);
        } catch (IllegalArgumentException e) {
            throw new UserInputException("Error saving to file: " + e.getMessage());
        } catch (Exception e) {
            throw new InternalErrorException("Error writing to file: " + e.getMessage(), e);
        }
    }
}
