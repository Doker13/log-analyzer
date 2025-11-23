package academy.logger.analyzer;

import academy.logger.parser.AccessLogEntry;
import java.util.List;

public interface LogAnalyzer {
    AnalysisResult analyze(List<AccessLogEntry> entries, List<String> fileNames);
}
