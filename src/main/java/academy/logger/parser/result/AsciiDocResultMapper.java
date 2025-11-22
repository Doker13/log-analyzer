package academy.logger.parser.result;


import academy.logger.analyzer.AnalysisResult;
import academy.logger.analyzer.RequestPerDate;
import academy.logger.analyzer.ResourceStat;
import academy.logger.analyzer.ResponseCodeStat;
import academy.logger.analyzer.ResponseSize;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

public class AsciiDocResultMapper implements ResultMapper {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @Override
    public String toString(AnalysisResult analysisResult) {
        StringBuilder adoc = new StringBuilder();

        adoc.append("= Отчёт по анализу логов\n\n");

        adoc.append("== Общая информация\n\n");
        adoc.append(buildGeneralInfoTable(analysisResult));

        adoc.append("\n== Размер ответа\n\n");
        adoc.append(buildResponseSizeTable(analysisResult.responseSizeInBytes()));

        adoc.append("\n== Топ запрашиваемых ресурсов\n\n");
        adoc.append(buildResourceStatTable(analysisResult.resources()));

        adoc.append("\n== Коды HTTP-ответов\n\n");
        adoc.append(buildResponseCodeTable(analysisResult.responseCodes()));

        adoc.append("\n== Распределение запросов по датам\n\n");
        adoc.append(buildRequestsPerDateTable(analysisResult.requestsPerDate()));

        if (analysisResult.uniqueProtocols() != null && !analysisResult.uniqueProtocols().isEmpty()) {
            adoc.append("\n== Используемые протоколы\n\n");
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

        return """
                [cols="2,1"]
                |===
                |Метрика                     |Значение

                |Общее количество запросов   |%s
                |Начальная дата              |%s
                |Конечная дата               |%s
                |===
                """.formatted(
            formatNumber(result.totalRequestsCount()),
            minDate != null ? minDate.format(DATE_FORMAT) : "—",
            maxDate != null ? maxDate.format(DATE_FORMAT) : "—"
        );
    }

    private String buildResponseSizeTable(ResponseSize size) {
        return """
                [cols="2,1"]
                |===
                |Метрика                       |Значение

                |Средний размер ответа         |%s
                |Максимальный размер ответа    |%s
                |95-й перцентиль (p95)         |%s
                |===
                """.formatted(
            formatBytes(size.average()),
            formatBytes(size.max()),
            formatBytes(size.p95())
        );
    }

    private String buildResourceStatTable(List<ResourceStat> resources) {
        if (resources == null || resources.isEmpty()) {
            return "| Ресурс | Количество\n| —      | —\n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("[cols=\"3,1\"]\n");
        sb.append("|===\n");
        sb.append("|Ресурс | Количество\n\n");

        resources.stream()
            .sorted((a, b) -> Integer.compare(b.totalRequestsCount(), a.totalRequestsCount()))
            .forEach(stat -> sb.append("| `%s` | %s\n\n".formatted(
                escapePipe(stat.resource()),
                formatNumber(stat.totalRequestsCount())
            )));

        sb.append("|===\n");
        return sb.toString();
    }

    private String buildResponseCodeTable(List<ResponseCodeStat> codes) {
        if (codes == null || codes.isEmpty()) {
            return "| Код | Название              | Количество\n| —   | —                     | —\n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("[cols=\"1,2,1\"]\n");
        sb.append("|===\n");
        sb.append("|Код | Название                  | Количество\n\n");

        codes.stream()
            .sorted((a, b) -> Integer.compare(b.totalResponsesCount(), a.totalResponsesCount()))
            .forEach(stat -> sb.append("|%d |%s |%s\n\n".formatted(
                stat.code(),
                getHttpStatusName(stat.code()),
                formatNumber(stat.totalResponsesCount())
            )));

        sb.append("|===\n");
        return sb.toString();
    }

    private String buildRequestsPerDateTable(List<RequestPerDate> perDate) {
        if (perDate == null || perDate.isEmpty()) {
            return "| Дата       | Запросов | Доля\n| —          | —        | —\n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("[cols=\"2,1,1\"]\n");
        sb.append("|===\n");
        sb.append("|Дата       |Запросов |Доля (%)\n\n");

        perDate.stream()
            .sorted(Comparator.comparing(RequestPerDate::date))
            .forEach(r -> sb.append("|%s |%s |%s%%\n\n".formatted(
                r.date().format(DATE_FORMAT),
                formatNumber(r.totalRequestsCount()),
                r.totalRequestsPercentage()
                    .setScale(2, RoundingMode.HALF_UP)
                    .stripTrailingZeros()
            )));

        sb.append("|===\n");
        return sb.toString();
    }

    private String buildProtocolsSection(List<String> protocols) {
        return "Используемые протоколы: " + String.join(", ", protocols.stream()
            .map(p -> "`" + p + "`")
            .toList()) + "\n";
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

    private String getHttpStatusName(int code) {
        return switch (code) {
            case 100 -> "Continue";
            case 200 -> "OK";
            case 201 -> "Created";
            case 204 -> "No Content";
            case 301 -> "Moved Permanently";
            case 302 -> "Found";
            case 304 -> "Not Modified";
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 405 -> "Method Not Allowed";
            case 500 -> "Internal Server Error";
            case 502 -> "Bad Gateway";
            case 503 -> "Service Unavailable";
            case 504 -> "Gateway Timeout";
            default -> "Unknown (" + code + ")";
        };
    }
}
