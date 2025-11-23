package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import academy.logger.IO.reader.FileReaderService;
import academy.logger.parser.AccessLogEntry;
import academy.logger.parser.LogParserService;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class LogFileParsingTest {

    FileReaderService readerService = new FileReaderService();
    LogParserService parserService = new LogParserService();

    @Test
    @DisplayName("На вход передан валидный локальный log-файл")
    void localFileProcessingTest() throws IOException {
        // Arrange
        String localPath = "src/test/resources/valid-local.log";

        // Act
        Map<String, List<String>> fileContent = readerService.read(localPath);
        List<AccessLogEntry> entries = parserService.parse(fileContent, null, null);

        // Assert
        assertFalse(fileContent.isEmpty());
        assertFalse(entries.isEmpty());
        assertTrue(entries.size() >= 5);
        assertTrue(entries.stream().allMatch(e -> e != null && e.timeLocal() != null));
    }

    @Test
    @DisplayName("На вход передан валидный удаленный log-файл")
    void remoteFileProcessingTest() throws IOException {
        // Arrange
        String remotePath = "http://example.com/access.log";
        FileReaderService readerService = spy(new FileReaderService());
        Map<String, List<String>> mockContent = Map.of(
                remotePath,
                List.of(
                        "93.180.5.10 - - [15/Oct/2024:10:12:34 +0300] \"GET /index.html HTTP/1.1\" 200 1234 \"-\" \"Mozilla/5.0\"",
                        "192.168.1.1 - - [15/Oct/2024:10:15:22 +0300] \"POST /api HTTP/1.1\" 404 567 \"http://example.com\" \"curl/7.68\""));
        doReturn(mockContent).when(readerService).read(remotePath);

        // Act
        Map<String, List<String>> fileContent = readerService.read(remotePath);
        List<AccessLogEntry> entries = parserService.parse(fileContent, null, null);

        // Assert
        assertFalse(fileContent.isEmpty());
        assertEquals(2, entries.size());
        assertEquals(200, entries.get(0).status());
        assertEquals(404, entries.get(1).status());
    }

    @Test
    @DisplayName("На вход передан валидный локальный log-файл, "
            + "часть строк в котором нужно отфильтровать по --from и --to")
    void localFileProcessingAndFilteringTest() throws IOException {
        // Arrange
        String localPath = "src/test/resources/valid-with-range.log";

        LocalDateTime from = LocalDateTime.of(2024, 10, 15, 11, 0, 0);
        LocalDateTime to = LocalDateTime.of(2024, 10, 15, 12, 0, 0);

        // Act
        Map<String, List<String>> fileContent = readerService.read(localPath);
        List<AccessLogEntry> allEntries = parserService.parse(fileContent, null, null);
        List<AccessLogEntry> filteredEntries = parserService.parse(fileContent, from, to);

        // Assert
        assertTrue(allEntries.size() > filteredEntries.size());
        assertTrue(filteredEntries.stream().allMatch(e -> {
            LocalDateTime t = e.timeLocal().toLocalDateTime();
            return !t.isBefore(from) && !t.isAfter(to);
        }));
        assertFalse(filteredEntries.isEmpty());
    }

    @Test
    @DisplayName("На вход передан локальный log-файл, часть строк в котором не подходит под формат")
    void damagedLocalFileProcessingTest() throws IOException {
        // Arrange
        String localPath = "src/test/resources/damaged.log";

        // Act
        Map<String, List<String>> fileContent = readerService.read(localPath);
        List<AccessLogEntry> entries = parserService.parse(fileContent, null, null);

        // Assert
        assertFalse(fileContent.isEmpty());
        assertFalse(entries.isEmpty(), "Хотя бы несколько строк должны распознаться");
        assertTrue(
                entries.size()
                        < fileContent.values().stream()
                                .flatMap(List::stream)
                                .filter(line -> line != null && !line.isBlank())
                                .count(),
                "Не все строки распознаны — часть битых строк должна быть пропущена");
        entries.forEach(entry -> assertNotNull(entry.timeLocal()));
    }
}
