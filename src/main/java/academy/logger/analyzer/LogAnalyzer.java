package academy.logger.analyzer;

import academy.logger.parser.AccessLogEntry;
import java.util.List;
import java.util.stream.Stream;

public interface LogAnalyzer {
    AnalysisResult analyze(Stream<AccessLogEntry> entryStream, List<String> fileNames);
}
