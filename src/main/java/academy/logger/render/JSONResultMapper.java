package academy.logger.render;

import academy.logger.analyzer.AnalysisResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class JSONResultMapper implements ResultMapper {

    public String toString(AnalysisResult analysisResult) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); // важно!
        return objectMapper.writerWithDefaultPrettyPrinter()
            .writeValueAsString(analysisResult);
    }
}
