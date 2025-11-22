package academy.logger.IO.writer;

public class FileWriterService {

    private final FileFormatValidator fileFormatValidator = new FileFormatValidator();
    private final FileWriter writer = new LocalFileWriter();


    public void write (String str, String path) {
        try {
            fileFormatValidator.validate(str);
        } catch (Exception e) {
            System.err.println("Error in file format: " + e.getMessage());
            return;
        }

        try {
            writer.write(str, path);
        } catch (Exception e) {
            System.err.println("Error writing to file: " + e.getMessage());
        }
    }
}
