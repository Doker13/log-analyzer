package academy.logger.parser.result;

import academy.logger.analyzer.AnalysisResult;

public interface ResultMapper {
    String toString(AnalysisResult analysisResult) throws Exception;
}
