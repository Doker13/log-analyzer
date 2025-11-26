package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class LogFileParsingTest {

    private final FileReaderService readerService = new FileReaderService();
    private final LogParserService parserService = new LogParserService();

    @Test
    @DisplayName("На вход передан валидный локальный log-файл")
    void localFileProcessingTest() throws IOException {

        String localPath = "src/test/resources/valid-local.log";

        Map<String, Stream<String>> fileContent = readerService.read(List.of(localPath));

        try (Stream<AccessLogEntry> entries = parserService.parse(fileContent, null, null)) {
            List<AccessLogEntry> list = entries.toList();

            assertFalse(fileContent.isEmpty());
            assertFalse(list.isEmpty());
            assertTrue(list.size() >= 5);
            assertTrue(list.stream().allMatch(e -> e.timeLocal() != null));
        }
    }

    @Test
    @DisplayName("На вход передан валидный удаленный log-файл")
    void remoteFileProcessingTest() throws IOException {
        String remotePath = "http://example.com/access.log";
        FileReaderService spied = spy(readerService);

        List<String> mockLines = List.of(
                "93.180.5.10 - - [15/Oct/2024:10:12:34 +0300] \"GET /index.html HTTP/1.1\" 200 1234 \"-\" \"Mozilla/5.0\"",
                "192.168.1.1 - - [15/Oct/2024:10:15:22 +0300] \"POST /api HTTP/1.1\" 404 567 \"http://example.com\" \"curl/7.68\"");

        Map<String, Stream<String>> mockMap = Map.of(remotePath, mockLines.stream());
        doReturn(mockMap).when(spied).read(List.of(remotePath));

        Map<String, Stream<String>> fileContent = spied.read(List.of(remotePath));

        try (Stream<AccessLogEntry> entries = parserService.parse(fileContent, null, null)) {
            List<AccessLogEntry> list = entries.toList();

            assertEquals(2, list.size());
            assertEquals(200, list.get(0).status());
            assertEquals(404, list.get(1).status());
        }
    }

    @Test
    @DisplayName(
            "На вход передан валидный локальный log-файл, часть строк в котором нужно отфильтровать по --from и --to")
    void localFileProcessingAndFilteringTest() throws IOException {
        String localPath = "src/test/resources/valid-with-range.log";

        LocalDateTime from = LocalDateTime.of(2024, 10, 15, 11, 0, 0);
        LocalDateTime to = LocalDateTime.of(2024, 10, 15, 12, 0, 0);

        Map<String, Stream<String>> content1 = readerService.read(List.of(localPath));
        List<AccessLogEntry> allEntries;
        try (Stream<AccessLogEntry> s = parserService.parse(content1, null, null)) {
            allEntries = s.toList();
        }

        Map<String, Stream<String>> content2 = readerService.read(List.of(localPath));
        List<AccessLogEntry> filteredEntries;
        try (Stream<AccessLogEntry> s = parserService.parse(content2, from, to)) {
            filteredEntries = s.toList();
        }

        assertTrue(allEntries.size() > filteredEntries.size(), "Без фильтра должно быть больше записей");
        assertFalse(filteredEntries.isEmpty(), "Должны остаться записи в диапазоне");

        assertTrue(filteredEntries.stream().allMatch(e -> {
            LocalDateTime t = e.timeLocal().toLocalDateTime();
            return !t.isBefore(from) && !t.isAfter(to);
        }));
    }

    @Test
    @DisplayName("На вход передан локальный log-файл, часть строк в котором не подходит под формат")
    void damagedLocalFileProcessingTest() throws IOException {
        String localPath = "src/test/resources/damaged.log";

        Map<String, Stream<String>> fileContentForCount = readerService.read(List.of(localPath));

        long totalNonBlankLines;
        try (var streams = fileContentForCount.values().stream()) {
            totalNonBlankLines = streams.flatMap(stream -> stream)
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .count();
        }

        Map<String, Stream<String>> fileContentForParse = readerService.read(List.of(localPath));

        List<AccessLogEntry> entries;
        try (Stream<AccessLogEntry> entryStream = parserService.parse(fileContentForParse, null, null)) {

            entries = entryStream.toList();
        }

        assertFalse(fileContentForParse.isEmpty());
        assertFalse(entries.isEmpty(), "Хотя бы несколько валидных строк должны распознаться");

        assertTrue(entries.size() < totalNonBlankLines, "Битые строки должны быть пропущены");
    }
}
