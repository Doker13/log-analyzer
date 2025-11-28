package academy.logger.render;

import academy.logger.dto.AnalysisResult;

public interface ResultMapper {
    String serialize(AnalysisResult analysisResult) throws Exception;
}
