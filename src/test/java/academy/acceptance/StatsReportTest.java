package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import academy.logger.IO.reader.FileReaderService;
import academy.logger.IO.writer.FileWriterService;
import academy.logger.IO.writer.FormatType;
import academy.logger.analyzer.AnalysisResult;
import academy.logger.parser.LogMapper;
import academy.logger.render.AsciiDocResultMapper;
import academy.logger.render.JSONResultMapper;
import academy.logger.render.MarkdownResultMapper;
import academy.logger.render.ResultMapper;
import academy.logger.render.ResultRenderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class StatsReportTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    static {
        OBJECT_MAPPER.registerModule(new JavaTimeModule());
        OBJECT_MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Test
    @DisplayName("Сохранение статистики в формате JSON")
    void jsonTest() throws Exception {
        ResultMapper resultMapper = new JSONResultMapper();
        ResultRenderService resultRenderService = new ResultRenderService(resultMapper);
        // Arrange
        String expectedJson = Files.readString(
                Path.of("src/test/resources/ideal.json"))
            .replaceAll("\\r\\n", "\n")
            .trim();

        AnalysisResult analysisResult = OBJECT_MAPPER.readValue(
            new File("src/test/resources/ideal.json"),
            AnalysisResult.class);

        // Act
        String actualJson = resultRenderService.toString(analysisResult);

        // Assert
        Assertions.assertNotNull(actualJson, "Результат не должен быть null");
        Assertions.assertEquals(
            expectedJson,
            actualJson.replaceAll("\\r\\n", "\n").trim(),
            "JSON должен совпадать с ожидаемым файлом ideal.json");
    }

    @Test
    @DisplayName("Сохранение статистики в формате MARKDOWN")
    void markdownTest() throws Exception {
        ResultMapper resultMapper = new MarkdownResultMapper();
        ResultRenderService resultRenderService = new ResultRenderService(resultMapper);
        // Arrange
        String expectedMarkdown = Files.readString(
                Path.of("src/test/resources/ideal.md"))
            .replaceAll("\\r\\n", "\n")
            .trim();

        AnalysisResult analysisResult = OBJECT_MAPPER.readValue(
            new File("src/test/resources/ideal.json"),
            AnalysisResult.class);

        System.setProperty("format", FormatType.MARKDOWN.name());

        // Act
        String actualMarkdown = resultRenderService.toString(analysisResult);

        // Assert
        Assertions.assertNotNull(actualMarkdown, "Markdown не должен быть null");
        Assertions.assertEquals(
            expectedMarkdown,
            actualMarkdown.replaceAll("\\r\\n", "\n").trim(),
            "Markdown должен совпадать с файлом ideal.md");
    }

    @Test
    @DisplayName("Сохранение статистики в формате ADOC")
    void adocTest() throws Exception {
        ResultMapper resultMapper = new AsciiDocResultMapper();
        ResultRenderService resultRenderService = new ResultRenderService(resultMapper);
        // Arrange
        String expectedAdoc = Files.readString(
                Path.of("src/test/resources/ideal.ad"))
            .replaceAll("\\r\\n", "\n")
            .trim();

        AnalysisResult analysisResult = OBJECT_MAPPER.readValue(
            new File("src/test/resources/ideal.json"),
            AnalysisResult.class);

        System.setProperty("format", FormatType.ASCII_DOC.name());

        // Act
        String actualAdoc = resultRenderService.toString(analysisResult);

        // Assert
        Assertions.assertNotNull(actualAdoc, "Asciidoc не должен быть null");
        Assertions.assertEquals(
            expectedAdoc,
            actualAdoc.replaceAll("\\r\\n", "\n").trim(),
            "ADOC должен совпадать с файлом ideal.ad");
    }
}
