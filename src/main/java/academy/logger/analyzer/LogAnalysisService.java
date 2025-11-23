package academy.logger.analyzer;

import academy.logger.parser.AccessLogEntry;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import java.util.Optional;

public class LogAnalysisService {

    private final LogAnalyzer logAnalyzer = new NginxLogAnalyzer();

    public AnalysisResult analyze(@NotNull List<AccessLogEntry> entries) {
        if (entries.isEmpty()) {
            throw new IllegalArgumentException("No log entries found");
        } else {
            return logAnalyzer.analyze(entries);
        }
    }
}
