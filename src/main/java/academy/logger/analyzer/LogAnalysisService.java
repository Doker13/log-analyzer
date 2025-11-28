package academy.logger.analyzer;

import academy.logger.dto.AccessLogEntry;
import academy.logger.dto.AnalysisResult;
import academy.logger.exception.InternalErrorException;
import java.util.List;
import java.util.stream.Stream;
import org.jetbrains.annotations.NotNull;

public class LogAnalysisService {

    private final LogAnalyzer logAnalyzer = new NginxLogAnalyzer();

    public AnalysisResult analyze(@NotNull Stream<AccessLogEntry> entries, @NotNull List<String> fileNames) {
        try {
            return logAnalyzer.analyze(entries, fileNames);
        } catch (Exception e) {
            throw new InternalErrorException("Error analyzing logs: " + e.getMessage(), e);
        }
    }
}
