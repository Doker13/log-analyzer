package academy.logger.analyzer;

import academy.logger.parser.AccessLogEntry;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public final class NginxLogAnalyzer implements LogAnalyzer {

    private static final double PERCENTILE = 95;
    private static final double THRESHOLD = 100.0;
    private static final int SCALE = 2;
    private static final int MAX_SIZE_RESOURCES = 10;

    public AnalysisResult analyze(List<AccessLogEntry> entries, List<String> fileNames) {

        int total = entries.size();

        List<Long> sizes = entries.stream().map(AccessLogEntry::bodyBytesSent).collect(Collectors.toList());

        long max = sizes.stream().mapToLong(Long::longValue).max().orElse(0L);
        BigDecimal average = computeAverage(sizes);
        BigDecimal p95 = computePercentile(sizes);

        Map<String, Long> resourceCounts = entries.stream()
                .map(AccessLogEntry::resource)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(r -> r, Collectors.counting()));

        List<ResourceStat> topResources = resourceCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(MAX_SIZE_RESOURCES)
                .map(e -> new ResourceStat(e.getKey(), e.getValue().intValue()))
                .collect(Collectors.toList());

        Map<Integer, Long> codeCounts = entries.stream()
                .map(AccessLogEntry::status)
                .collect(Collectors.groupingBy(s -> s, Collectors.counting()));

        List<ResponseCodeStat> responseCodes = codeCounts.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(e -> new ResponseCodeStat(e.getKey(), e.getValue().intValue()))
                .collect(Collectors.toList());

        Map<LocalDate, Long> perDateCounts = entries.stream()
                .map(AccessLogEntry::timeLocal)
                .filter(Objects::nonNull)
                .map(OffsetDateTime::toLocalDate)
                .collect(Collectors.groupingBy(d -> d, Collectors.counting()));

        List<RequestPerDate> requestsPerDate = perDateCounts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> {
                    LocalDate date = e.getKey().atStartOfDay().toLocalDate();
                    int count = e.getValue().intValue();
                    BigDecimal percentage =
                            total == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(THRESHOLD * count / total);
                    percentage = percentage.setScale(SCALE, RoundingMode.HALF_UP);
                    DayOfWeek weekday = date.getDayOfWeek();
                    return new RequestPerDate(date, weekday, count, percentage);
                })
                .collect(Collectors.toList());

        Set<String> protocols = entries.stream().map(AccessLogEntry::protocol).collect(Collectors.toSet());
        List<String> uniqueProtocols = protocols.stream().sorted().collect(Collectors.toList());

        ResponseSize responseSize = new ResponseSize(
                average.setScale(SCALE, RoundingMode.HALF_UP),
                BigDecimal.valueOf(max).setScale(SCALE, RoundingMode.HALF_UP),
                p95.setScale(SCALE, RoundingMode.HALF_UP));

        return new AnalysisResult(
                fileNames, total, responseSize, topResources, responseCodes, requestsPerDate, uniqueProtocols);
    }

    private static BigDecimal computeAverage(List<Long> values) {
        if (values.isEmpty()) return BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);
        long sum = 0L;
        for (Long v : values) sum += v;
        double avg = (double) sum / values.size();
        return BigDecimal.valueOf(avg).setScale(SCALE, RoundingMode.HALF_UP);
    }

    private static BigDecimal computePercentile(List<Long> values) {
        if (values.isEmpty()) return BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);

        List<Long> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        int n = sorted.size();

        double p = PERCENTILE / 100.0;
        double rank = p * (n - 1);
        int index = (int) rank;
        double fraction = rank - index;

        if (index >= n - 1) {
            return BigDecimal.valueOf(sorted.get(n - 1)).setScale(SCALE, RoundingMode.HALF_UP);
        }

        long lower = sorted.get(index);
        long upper = sorted.get(index + 1);
        double result = lower + fraction * (upper - lower);

        return BigDecimal.valueOf(result).setScale(SCALE, RoundingMode.HALF_UP);
    }
}
