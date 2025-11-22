package academy.logger.parser.result;

import academy.logger.analyzer.AnalysisResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JSONResultMapper implements ResultMapper {

    public String toString(AnalysisResult analysisResult) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.writeValueAsString(analysisResult);
    }
}
