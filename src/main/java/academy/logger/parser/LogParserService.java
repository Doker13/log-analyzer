package academy.logger.parser;

import academy.logger.dto.AccessLogEntry;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

public class LogParserService {
    private static final Logger log = LogManager.getLogger(LogParserService.class);

    private final LogParser parser = new NginxLogParser();
    private final LogMapper mapper = new NginxLogMapper();

    public Stream<AccessLogEntry> parse(
            @NotNull Map<String, Stream<String>> fileStreams, LocalDateTime from, LocalDateTime to) {

        return fileStreams.entrySet().stream().flatMap(entry -> {
            String fileName = entry.getKey();
            Stream<String> lines = Objects.requireNonNull(entry.getValue());

            var lineNumber = new Object() {
                long value = 1;
            };

            return lines.<AccessLogEntry>mapMulti((line, downstream) -> {
                        lineNumber.value++;

                        parser.parseLine(line)
                                .ifPresentOrElse(
                                        matcher -> {
                                            try {
                                                AccessLogEntry logEntry = mapper.toEntry(matcher);
                                                LocalDateTime logTime =
                                                        logEntry.timeLocal().toLocalDateTime();

                                                if (isWithinTimeRange(logTime, from, to)) {
                                                    downstream.accept(logEntry);
                                                }
                                            } catch (Exception e) {
                                                log.warn(
                                                        "Failed to map log in file {} at line {}: {} - error: {}",
                                                        fileName,
                                                        lineNumber.value - 1,
                                                        line.trim(),
                                                        e.toString());
                                            }
                                        },
                                        () -> log.warn(
                                                "Malformed log line in file {} at line {}: {}",
                                                fileName,
                                                lineNumber.value - 1,
                                                line.trim()));
                    })
                    .onClose(lines::close);
        });
    }

    private boolean isWithinTimeRange(LocalDateTime logTime, LocalDateTime from, LocalDateTime to) {
        if (from != null && logTime.isBefore(from)) return false;
        return to == null || !logTime.isAfter(to);
    }
}
