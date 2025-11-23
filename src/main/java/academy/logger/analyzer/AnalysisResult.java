package academy.logger.analyzer;

import java.util.List;

public record AnalysisResult(
        List<String> files,
        int totalRequestsCount,
        ResponseSize responseSizeInBytes,
        List<ResourceStat> resources,
        List<ResponseCodeStat> responseCodes,
        List<RequestPerDate> requestsPerDate,
        List<String> uniqueProtocols) {}
