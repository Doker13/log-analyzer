package academy.acceptance;

import static org.junit.jupiter.api.Assertions.fail;

import academy.logger.IO.reader.FileReaderService;
import academy.logger.IO.writer.FileWriterService;
import academy.logger.IO.writer.FormatType;
import academy.logger.analyzer.AnalysisResult;
import academy.logger.analyzer.LogAnalysisService;
import academy.logger.parser.AccessLogEntry;
import academy.logger.parser.LogParserService;
import academy.logger.render.JSONResultMapper;
import academy.logger.render.ResultMapper;
import academy.logger.render.ResultRenderService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StatsCalculationTest {

    private static final Path EXPECTED_JSON = Paths.get("src/test/resources/ideal.json");
    private static final Path ACTUAL_JSON = Paths.get("src/test/resources/tmp.json");

    @Test
    @DisplayName("Расчет статистики на основании локального log-файла — счастливый путь")
    void happyPathTest() throws IOException {
        // Arrange
        FileReaderService fileReaderService = new FileReaderService();
        LogParserService logParserService = new LogParserService();
        LogAnalysisService logAnalysisService = new LogAnalysisService();
        ResultMapper resultMapper = new JSONResultMapper();
        ResultRenderService resultRenderService = new ResultRenderService(resultMapper);
        FileWriterService fileWriterService = new FileWriterService();

        Files.deleteIfExists(ACTUAL_JSON);

        try {
            // Act
            Map<String, Stream<String>> input = fileReaderService.read(List.of("src/test/resources/logs.txt"));
            Stream<AccessLogEntry> entries = logParserService.parse(input, null, null);
            AnalysisResult result =
                    logAnalysisService.analyze(entries, input.keySet().stream().toList());
            String resultStr = resultRenderService.toString(result);
            fileWriterService.write(resultStr, ACTUAL_JSON.toString(), FormatType.JSON);

            // Assert
            assertJsonEquals(EXPECTED_JSON, ACTUAL_JSON);

        } finally {
            Files.deleteIfExists(ACTUAL_JSON);
        }
    }

    private void assertJsonEquals(Path expected, Path actual) throws IOException {
        ObjectMapper mapper = new ObjectMapper();

        JsonNode expectedTree = mapper.readTree(expected.toFile());
        JsonNode actualTree = mapper.readTree(actual.toFile());

        if (!expectedTree.equals(actualTree)) {
            String message = String.format(
                    "JSON files differ!\nExpected: %s\nActual:   %s\n\n"
                            + "Expected content:\n%s\n\nActual content:\n%s",
                    expected, actual, Files.readString(expected), Files.readString(actual));
            fail(message);
        }
    }
}
