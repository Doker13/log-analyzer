package academy.logger.analyzer;

import academy.logger.parser.AccessLogEntry;
import java.util.List;
import org.jetbrains.annotations.NotNull;

public class LogAnalysisService {

    private final LogAnalyzer logAnalyzer = new NginxLogAnalyzer();

    public AnalysisResult analyze(@NotNull List<AccessLogEntry> entries, @NotNull List<String> fileNames) {
        if (entries.isEmpty()) {
            throw new IllegalArgumentException("No log entries found");
        } else {
            return logAnalyzer.analyze(entries, fileNames);
        }
    }
}
