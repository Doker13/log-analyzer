package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.Application;
import academy.logger.exception.UserInputException;
import academy.logger.io.reader.FileReaderService;
import academy.logger.io.writer.FileWriterService;
import academy.logger.io.writer.FormatType;
import academy.logger.util.LocalDateTimeConverter;
import academy.logger.util.TimeValidator;
import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

public class ArgumentValidationTest {

    private final FileReaderService fileReaderService = new FileReaderService();
    private final FileWriterService fileWriterService = new FileWriterService();

    private final Application app = new Application();
    private final CommandLine cmd;

    {
        cmd = new CommandLine(app);
        cmd.setCaseInsensitiveEnumValuesAllowed(true);
    }

    @Test
    @DisplayName("На вход передан несуществующий локальный файл")
    void test1() {
        // Arrange
        String path = "src/test/resources/non_existent_log.txt";

        // Act & Assert
        assertThrows(UserInputException.class, () -> fileReaderService.read(List.of(path)));
    }

    @Test
    @DisplayName("На вход передан несуществующий удаленный файл")
    void test2() {
        // Arrange
        String path = "https://example.com/non-existent-log.txt";

        // Act & Assert
        assertThrows(UserInputException.class, () -> fileReaderService.read(List.of(path)));
    }

    @ParameterizedTest
    @ValueSource(strings = {".docx", ".pdf", ".xlsx", ".jpg"})
    @DisplayName("На вход передан файл в неподдерживаемом формате")
    void test3(String extension) {
        // Arrange
        String path = "src/test/resources/sample" + extension;

        // Act & Assert
        assertThrows(UserInputException.class, () -> fileReaderService.read(List.of(path)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"2025.01.01-10:30", "today", "yesterday", "invalid-date", ""})
    @DisplayName("На вход переданы невалидные параметры --from / --to - {0}")
    void test4(String from) {
        // Arrange
        LocalDateTimeConverter converter = new LocalDateTimeConverter();

        // Act
        Exception ex = assertThrows(CommandLine.TypeConversionException.class, () -> converter.convert(from));

        // Assert
        assertTrue(ex.getMessage().contains("Unable to parse date")
                || ex.getMessage().contains("Date cannot be empty"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"txt", "xml", "csv", "html"})
    @DisplayName("Результаты запрошены в неподдерживаемом формате {0}")
    void test5(String format) {
        // Arrange
        String outputPath = "results." + format;

        // Act & Assert
        assertThrows(UserInputException.class, () -> fileWriterService.write("data", outputPath, FormatType.JSON));
    }

    @ParameterizedTest
    @MethodSource("test6ArgumentsSource")
    @DisplayName("По пути в аргументе --output указан файл с некоректным расширением")
    void test6(String formatArg, String outputArg) {
        // Arrange & Act & Assert
        assertThrows(
                UserInputException.class,
                () -> fileWriterService.write(
                        new File(outputArg).getName(), outputArg, FormatType.valueOf(formatArg.toUpperCase())));
    }

    @Test
    @DisplayName("По пути в аргументе --output уже существует файл")
    void test7() {
        // Arrange
        String existingFile = "src/test/resources/existing_output.md";

        // Act & Assert
        assertThrows(
                UserInputException.class,
                () -> fileWriterService.write("new content", existingFile, FormatType.MARKDOWN));
    }

    @ParameterizedTest
    @ValueSource(strings = {"--path", "--output", "--format", "-p", "-o", "-fmt"})
    @DisplayName("На вход не передан обязательный параметр \"{0}\"")
    void test8(String missingOption) {
        // Arrange
        String[] args =
                switch (missingOption) {
                    case "--path", "-p" -> new String[] {"--output", "out.md", "--format", "markdown"};
                    case "--output", "-o" -> new String[] {"--path", "log.txt", "--format", "markdown"};
                    case "--format", "-fmt" -> new String[] {"--path", "log.txt", "--output", "out.md"};
                    default -> new String[0];
                };

        // Act
        Exception ex = assertThrows(CommandLine.MissingParameterException.class, () -> cmd.parseArgs(args));

        // Assert
        assertTrue(ex.getMessage().contains("Missing required option"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"--input", "--filter", "--verbose", "--unknown", "-x"})
    @DisplayName("На вход передан неподдерживаемый параметр \"{0}\"")
    void test9(String unknownOption) {
        // Arrange
        String[] args =
                new String[] {unknownOption, "value", "--path", "log.txt", "--output", "out.md", "--format", "markdown"
                };

        // Act
        Exception ex = assertThrows(CommandLine.UnmatchedArgumentException.class, () -> cmd.parseArgs(args));

        // Assert
        assertTrue(ex.getMessage().contains("Unknown option"));
    }

    @Test
    @DisplayName("Значение параметра --from больше, чем значение параметра --to")
    void test10() {
        // Arrange
        LocalDateTime from = LocalDateTime.of(2025, 1, 10, 12, 0);
        LocalDateTime to = LocalDateTime.of(2025, 1, 5, 12, 0);

        // Act & Assert
        assertThrows(UserInputException.class, () -> TimeValidator.isValidTime(from, to));
    }

    private static Stream<Arguments> test6ArgumentsSource() {
        return Stream.of(
                Arguments.of("markdown", "./results.txt"),
                Arguments.of("json", "./results.md"),
                Arguments.of("ascii_doc", "./results.ad1"));
    }
}
