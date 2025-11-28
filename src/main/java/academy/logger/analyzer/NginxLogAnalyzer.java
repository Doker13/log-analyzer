package academy.logger.analyzer;

import academy.logger.dto.AccessLogEntry;
import academy.logger.dto.AnalysisResult;
import academy.logger.dto.DetailedStats;
import academy.logger.dto.GroupKey;
import academy.logger.dto.RequestPerDate;
import academy.logger.dto.ResourceStat;
import academy.logger.dto.ResponseCodeStat;
import academy.logger.dto.ResponseSize;
import academy.logger.dto.SizeStats;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class NginxLogAnalyzer implements LogAnalyzer {

    private static final double PERCENTILE = 95.0;
    private static final double THRESHOLD = 100.0;
    private static final int SCALE = 2;
    private static final int MAX_SIZE_RESOURCES = 10;

    @Override
    public AnalysisResult analyze(Stream<AccessLogEntry> entryStream, List<String> fileNames) {
        Objects.requireNonNull(entryStream);
        Objects.requireNonNull(fileNames);

        return entryStream.collect(Collectors.teeing(
                Collectors.collectingAndThen(
                        Collectors.mapping(AccessLogEntry::bodyBytesSent, Collectors.toList()), sizes -> {
                            int total = sizes.size();
                            long max = sizes.stream()
                                    .mapToLong(Long::longValue)
                                    .max()
                                    .orElse(0L);
                            BigDecimal avg = computeAverage(sizes);
                            BigDecimal p95 = computePercentile(sizes);
                            return new SizeStats(total, max, avg, p95);
                        }),
                Collectors.collectingAndThen(
                        Collectors.groupingBy(
                                entry -> new GroupKey(
                                        entry.resource(),
                                        entry.status(),
                                        Optional.ofNullable(entry.timeLocal())
                                                .map(OffsetDateTime::toLocalDate)
                                                .orElse(null),
                                        entry.protocol()),
                                Collectors.counting()),
                        this::buildDetailedStats),
                (sizeStats, detailedStats) -> new AnalysisResult(
                        fileNames,
                        sizeStats.total(),
                        new ResponseSize(
                                sizeStats.average().setScale(SCALE, RoundingMode.HALF_UP),
                                BigDecimal.valueOf(sizeStats.max()).setScale(SCALE, RoundingMode.HALF_UP),
                                sizeStats.p95().setScale(SCALE, RoundingMode.HALF_UP)),
                        detailedStats.resources(),
                        detailedStats.codes(),
                        detailedStats.perDate(),
                        detailedStats.protocols())));
    }

    private DetailedStats buildDetailedStats(Map<GroupKey, Long> map) {
        int total = map.values().stream().mapToInt(Long::intValue).sum();

        List<ResourceStat> topResource = map.entrySet().stream()
                .filter(e -> e.getKey().resource() != null)
                .collect(Collectors.groupingBy(e -> e.getKey().resource(), Collectors.summingLong(Map.Entry::getValue)))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(MAX_SIZE_RESOURCES)
                .map(e -> new ResourceStat(e.getKey(), e.getValue().intValue()))
                .toList();

        List<ResponseCodeStat> codeStats = map.entrySet().stream()
                .filter(e -> e.getKey().status() != null)
                .collect(Collectors.groupingBy(e -> e.getKey().status(), Collectors.summingLong(Map.Entry::getValue)))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(e -> new ResponseCodeStat(e.getKey(), e.getValue().intValue()))
                .toList();

        Map<LocalDate, Long> perDateMap = map.entrySet().stream()
                .filter(e -> e.getKey().date() != null)
                .collect(Collectors.groupingBy(e -> e.getKey().date(), Collectors.summingLong(Map.Entry::getValue)));

        List<RequestPerDate> requestsPerDate = perDateMap.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> {
                    LocalDate date = e.getKey();
                    int count = e.getValue().intValue();
                    BigDecimal percentage = total == 0
                            ? BigDecimal.ZERO
                            : BigDecimal.valueOf(THRESHOLD * count / (double) total)
                                    .setScale(SCALE, RoundingMode.HALF_UP);
                    return new RequestPerDate(date, date.getDayOfWeek(), count, percentage);
                })
                .toList();

        List<String> uniqueProtocols = map.keySet().stream()
                .map(GroupKey::protocol)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();

        return new DetailedStats(topResource, codeStats, requestsPerDate, uniqueProtocols);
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
