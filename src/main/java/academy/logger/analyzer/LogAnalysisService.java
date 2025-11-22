package academy.logger.analyzer;

import academy.logger.parser.AccessLogEntry;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import java.util.Optional;

public class LogAnalysisService {

    private final LogAnalyzer logAnalyzer = new NginxLogAnalyzer();

    public Optional<AnalysisResult> analyze(@NotNull List<AccessLogEntry> entries) {
        if (entries.isEmpty()) {
            return Optional.empty();
        } else {
            return Optional.of(logAnalyzer.analyze(entries));
        }
    }
}
