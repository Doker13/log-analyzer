package academy.logger.render;

import academy.logger.analyzer.AnalysisResult;
import academy.logger.analyzer.RequestPerDate;
import academy.logger.analyzer.ResourceStat;
import academy.logger.analyzer.ResponseCodeStat;
import academy.logger.analyzer.ResponseSize;
import academy.logger.util.HttpStatus;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

public class AsciiDocResultMapper implements ResultMapper {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final String LS = System.lineSeparator();

    @Override
    public String toString(AnalysisResult analysisResult) {
        StringBuilder adoc = new StringBuilder();
        adoc.append("= Отчёт по анализу логов").append(LS).append(LS);
        adoc.append("== Общая информация").append(LS).append(LS);
        adoc.append(buildGeneralInfoTable(analysisResult));
        adoc.append(LS).append("== Размер ответа").append(LS).append(LS);
        adoc.append(buildResponseSizeTable(analysisResult.responseSizeInBytes()));
        adoc.append(LS).append("== Топ запрашиваемых ресурсов").append(LS).append(LS);
        adoc.append(buildResourceStatTable(analysisResult.resources()));
        adoc.append(LS).append("== Коды HTTP-ответов").append(LS).append(LS);
        adoc.append(buildResponseCodeTable(analysisResult.responseCodes()));
        adoc.append(LS).append("== Распределение запросов по датам").append(LS).append(LS);
        adoc.append(buildRequestsPerDateTable(analysisResult.requestsPerDate()));
        if (analysisResult.uniqueProtocols() != null
                && !analysisResult.uniqueProtocols().isEmpty()) {
            adoc.append(LS).append("== Используемые протоколы").append(LS).append(LS);
            adoc.append(buildProtocolsSection(analysisResult.uniqueProtocols()));
        }
        return adoc.toString();
    }

    private String buildGeneralInfoTable(AnalysisResult result) {
        LocalDate minDate = result.requestsPerDate().stream()
                .map(RequestPerDate::date)
                .min(LocalDate::compareTo)
                .orElse(null);
        LocalDate maxDate = result.requestsPerDate().stream()
                .map(RequestPerDate::date)
                .max(LocalDate::compareTo)
                .orElse(null);

        String startDate = minDate != null ? minDate.format(DATE_FORMAT) : "—";
        String endDate = maxDate != null ? maxDate.format(DATE_FORMAT) : "—";

        return String.format(
                "[cols=\"2,1\"]%n" + "|===%n"
                        + "|Метрика |Значение%n"
                        + "%n"
                        + "|Общее количество запросов |%s%n"
                        + "|Начальная дата |%s%n"
                        + "|Конечная дата |%s%n"
                        + "|===%n",
                formatNumber(result.totalRequestsCount()), startDate, endDate);
    }

    private String buildResponseSizeTable(ResponseSize size) {
        return String.format(
                "[cols=\"2,1\"]%n" + "|===%n"
                        + "|Метрика |Значение%n"
                        + "%n"
                        + "|Средний размер ответа |%s%n"
                        + "|Максимальный размер ответа |%s%n"
                        + "|95-й перцентиль (p95) |%s%n"
                        + "|===%n",
                formatBytes(size.average()), formatBytes(size.max()), formatBytes(size.p95()));
    }

    private String buildResourceStatTable(List<ResourceStat> resources) {
        if (resources == null || resources.isEmpty()) {
            return "| Ресурс | Количество%n| — | —%n";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("[cols=\"3,1\"]").append(LS);
        sb.append("|===").append(LS);
        sb.append("|Ресурс | Количество").append(LS).append(LS);
        resources.stream()
                .sorted((a, b) -> Integer.compare(b.totalRequestsCount(), a.totalRequestsCount()))
                .forEach(stat -> sb.append("| `%s` | %s%n%n"
                        .formatted(escapePipe(stat.resource()), formatNumber(stat.totalRequestsCount()))));
        sb.append("|===").append(LS);
        return sb.toString();
    }

    private String buildResponseCodeTable(List<ResponseCodeStat> codes) {
        if (codes == null || codes.isEmpty()) {
            return "| Код | Название | Количество%n| — | — | —%n";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("[cols=\"1,2,1\"]").append(LS);
        sb.append("|===").append(LS);
        sb.append("|Код | Название | Количество").append(LS).append(LS);
        codes.stream()
                .sorted((a, b) -> Integer.compare(b.totalResponsesCount(), a.totalResponsesCount()))
                .forEach(stat -> sb.append("|%d |%s |%s%n%n"
                        .formatted(
                                stat.code(),
                                HttpStatus.getName(stat.code()),
                                formatNumber(stat.totalResponsesCount()))));
        sb.append("|===").append(LS);
        return sb.toString();
    }

    private String buildRequestsPerDateTable(List<RequestPerDate> perDate) {
        if (perDate == null || perDate.isEmpty()) {
            return "| Дата | Запросов | Доля%n| — | — | —%n";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("[cols=\"2,1,1\"]").append(LS);
        sb.append("|===").append(LS);
        sb.append("|Дата |Запросов |Доля (%)").append(LS).append(LS);
        perDate.stream()
                .sorted(Comparator.comparing(RequestPerDate::date))
                .forEach(r -> sb.append("|%s |%s |%s%%%n%n"
                        .formatted(
                                r.date().format(DATE_FORMAT),
                                formatNumber(r.totalRequestsCount()),
                                r.totalRequestsPercentage()
                                        .setScale(2, RoundingMode.HALF_UP)
                                        .stripTrailingZeros())));
        sb.append("|===").append(LS);
        return sb.toString();
    }

    private String buildProtocolsSection(List<String> protocols) {
        return "Используемые протоколы: "
                + String.join(", ", protocols.stream().map(p -> "`" + p + "`").toList())
                + LS;
    }

    private String formatNumber(int number) {
        return String.format("%,d", number).replace(',', ' ');
    }

    private String formatBytes(BigDecimal bytes) {
        if (bytes == null || bytes.signum() == 0) return "0 б";
        return String.format("%,.0f б", bytes).replace(',', ' ');
    }

    private String escapePipe(String s) {
        return s.replace("|", "\\|");
    }
}
