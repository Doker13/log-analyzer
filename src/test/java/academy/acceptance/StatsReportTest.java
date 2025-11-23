package academy.acceptance;

import academy.logger.analyzer.AnalysisResult;
import academy.logger.render.AsciiDocResultMapper;
import academy.logger.render.JSONResultMapper;
import academy.logger.render.MarkdownResultMapper;
import academy.logger.render.ResultMapper;
import academy.logger.render.ResultRenderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.File;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
        AnalysisResult analysisResult =
                OBJECT_MAPPER.readValue(new File("src/test/resources/ideal.json"), AnalysisResult.class);

        // Act & Assert
        Assertions.assertDoesNotThrow(() -> resultRenderService.toString(analysisResult));
    }

    @Test
    @DisplayName("Сохранение статистики в формате MARKDOWN")
    void markdownTest() throws Exception {
        ResultMapper resultMapper = new MarkdownResultMapper();
        ResultRenderService resultRenderService = new ResultRenderService(resultMapper);

        // Arrange
        AnalysisResult analysisResult =
                OBJECT_MAPPER.readValue(new File("src/test/resources/ideal.json"), AnalysisResult.class);

        // Act & Assert
        Assertions.assertDoesNotThrow(() -> resultRenderService.toString(analysisResult));
    }

    @Test
    @DisplayName("Сохранение статистики в формате ADOC")
    void adocTest() throws Exception {
        ResultMapper resultMapper = new AsciiDocResultMapper();
        ResultRenderService resultRenderService = new ResultRenderService(resultMapper);

        // Arrange
        AnalysisResult analysisResult =
                OBJECT_MAPPER.readValue(new File("src/test/resources/ideal.json"), AnalysisResult.class);

        // Act & Assert
        Assertions.assertDoesNotThrow(() -> resultRenderService.toString(analysisResult));
    }
}
