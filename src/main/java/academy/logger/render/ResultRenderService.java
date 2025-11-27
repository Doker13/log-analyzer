package academy.logger.render;

import academy.logger.dto.AnalysisResult;
import academy.logger.exception.InternalErrorException;
import org.jetbrains.annotations.NotNull;

public class ResultRenderService {

    private final ResultMapper resultMapper;

    public ResultRenderService(ResultMapper resultMapper) {
        this.resultMapper = resultMapper;
    }

    public String serialize(@NotNull AnalysisResult analysisResult) {
        String resultString;
        try {
            resultString = resultMapper.serialize(analysisResult);
        } catch (Exception e) {
            throw new InternalErrorException("Error parsing result: " + e.getMessage());
        }

        return resultString;
    }
}
