package academy.logger.analyzer;

import java.util.List;

public record DetailedStats(
        List<ResourceStat> resources,
        List<ResponseCodeStat> codes,
        List<RequestPerDate> perDate,
        List<String> protocols) {}
