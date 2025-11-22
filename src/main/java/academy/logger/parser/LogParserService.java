package academy.logger.parser;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;

public class LogParserService {
    private static final Logger log = LoggerFactory.getLogger(LogParserService.class);

    private final NginxLogParser parser = new NginxLogParser();
    private final NginxLogMapper mapper = new NginxLogMapper();

    public List<AccessLogEntry> parse(@NotNull List<String> lines) {
        List<AccessLogEntry> entries = new ArrayList<>();

        int index = 0;
        for (String line : lines) {
            index++;
            if (line == null || line.isEmpty()) {
                log.warn("Empty or null log line at index {} - skipping", index);
                continue;
            }

            Optional<Matcher> parsed = parser.parseLine(line);
            if (parsed.isEmpty()) {
                log.warn("Malformed nginx log line at index {}: {}", index, line);
                continue;
            }

            try {
                entries.add(mapper.toEntry(parsed.get()));
            } catch (Exception ex) {
                log.warn("Failed to map log at line {}: {} - error: {}", index, line, ex.getMessage());
            }
        }

        return entries;
    }
}
