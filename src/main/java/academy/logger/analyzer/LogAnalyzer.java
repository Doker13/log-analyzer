package academy.logger.analyzer;

import academy.logger.dto.AnalysisResult;
import academy.logger.dto.AccessLogEntry;
import java.util.List;
import java.util.stream.Stream;

public interface LogAnalyzer {
    AnalysisResult analyze(Stream<AccessLogEntry> entryStream, List<String> fileNames);
}
