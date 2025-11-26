package academy.logger.parser;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.stream.Stream;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogParserService {
    private static final Logger log = LoggerFactory.getLogger(LogParserService.class);

    private final LogParser parser = new NginxLogParser();
    private final LogMapper mapper = new NginxLogMapper();

    @NotNull
    public Stream<AccessLogEntry> parse(
            @NotNull Map<String, Stream<String>> fileStreams, LocalDateTime from, LocalDateTime to) {

        return fileStreams.entrySet().stream().flatMap(entry -> {
            String fileName = entry.getKey();
            Stream<String> lines = Objects.requireNonNull(entry.getValue());

            var lineNumber = new Object() {
                long value = 1;
            };

            return lines.<AccessLogEntry>mapMulti((line, downstream) -> {
                        if (line == null || line.isBlank()) {
                            lineNumber.value++;
                            return;
                        }

                        Matcher matcher = parser.parseLine(line)
                                .orElseThrow(() -> new IllegalArgumentException("Failed to parse log line"));

                        if (matcher == null) {
                            log.warn(
                                    "Malformed log line in file {} at line {}: {}",
                                    fileName,
                                    lineNumber.value,
                                    line.trim());
                            lineNumber.value++;
                            return;
                        }

                        try {
                            AccessLogEntry logEntry = mapper.toEntry(matcher);
                            LocalDateTime logTime = logEntry.timeLocal().toLocalDateTime();

                            if (isWithinTimeRange(logTime, from, to)) {
                                downstream.accept(logEntry);
                            }
                        } catch (Exception ex) {
                            log.warn(
                                    "Failed to map log in file {} at line {}: {} - error: {}",
                                    fileName,
                                    lineNumber.value,
                                    line.trim(),
                                    ex.toString());
                        }

                        lineNumber.value++;
                    })
                    .onClose(lines::close);
        });
    }

    private boolean isWithinTimeRange(LocalDateTime logTime, LocalDateTime from, LocalDateTime to) {
        if (from != null && logTime.isBefore(from)) return false;
        return to == null || !logTime.isAfter(to);
    }
}
