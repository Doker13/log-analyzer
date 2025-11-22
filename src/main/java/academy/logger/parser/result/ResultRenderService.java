package academy.logger.parser.result;

import academy.logger.analyzer.AnalysisResult;
import org.jetbrains.annotations.NotNull;

public class ResultRenderService {

    private final ResultMapper resultMapper;

    ResultRenderService(ResultMapper resultMapper) {
        this.resultMapper = resultMapper;
    }

    public String toString (@NotNull AnalysisResult analysisResult) {
        String resultString = null;
        try {
            resultString = resultMapper.toString(analysisResult);
        } catch (Exception e) {
            System.err.println("Error parsing result: " + e.getMessage());
        }

        return resultString;
    }
}
