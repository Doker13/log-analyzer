package academy.logger.render;

import academy.logger.dto.AnalysisResult;

public interface ResultMapper {
    String toString(AnalysisResult analysisResult) throws Exception;
}
