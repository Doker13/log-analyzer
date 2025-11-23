package academy.logger.render;

import academy.logger.analyzer.AnalysisResult;

public interface ResultMapper {
    String toString(AnalysisResult analysisResult) throws Exception;
}
