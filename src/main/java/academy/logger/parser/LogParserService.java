package academy.logger.parser;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;

public class LogParserService {
    private static final Logger log = LoggerFactory.getLogger(LogParserService.class);

    private final LogParser parser = new NginxLogParser();
    private final LogMapper mapper = new NginxLogMapper();

    public List<AccessLogEntry> parse(@NotNull Map<String, List<String>> fileLines, LocalDateTime from, LocalDateTime to) {
        List<AccessLogEntry> entries = new ArrayList<>();

        for (Map.Entry<String, List<String>> entry : fileLines.entrySet()) {
            String fileName = entry.getKey();
            List<String> lines = entry.getValue();

            int lineIndex = 1;
            for (String line : lines) {
                if (line == null || line.isBlank()) {
                    log.warn("Empty log line in file {} at line {}", fileName, lineIndex);
                    // System.out.println("Empty log line in file " + fileName + " at line " + lineIndex);
                    lineIndex++;
                    continue;
                }

                Optional<Matcher> parsed = parser.parseLine(line);
                if (parsed.isEmpty()) {
                    log.warn("Malformed log line in file {} at line {}: {}", fileName, lineIndex, line.trim());
                    // System.out.println("Malformed log line in file " + fileName + " at line " + lineIndex + ": " + line);
                    lineIndex++;
                    continue;
                }

                AccessLogEntry logEntry = null;
                try {
                    logEntry = mapper.toEntry(parsed.get());
                } catch (Exception ex) {
                    log.warn("Failed to map log in file {} at line {}: {} - error: {}",
                        fileName, lineIndex, line.trim(), ex.getMessage());
                    // System.out.println("Failed to map log in file " + fileName + " at line " + lineIndex + ": " + line + " - error: " + ex.getMessage());
                    continue;
                }

                LocalDateTime logTime = Objects.requireNonNull(logEntry).timeLocal().toLocalDateTime();
                if (isWithinTimeRange(logTime, from, to)) {
                    entries.add(logEntry);
                }
                lineIndex++;
            }
        }

        return entries;
    }

    private boolean isWithinTimeRange(LocalDateTime logTime, LocalDateTime from, LocalDateTime to) {
        if (from != null && to != null) {
            return !logTime.isBefore(from) && !logTime.isAfter(to);
        } else if (from != null) {
            return !logTime.isBefore(from);
        } else if (to != null) {
            return !logTime.isAfter(to);
        } else {
            return true;
        }
    }
}
