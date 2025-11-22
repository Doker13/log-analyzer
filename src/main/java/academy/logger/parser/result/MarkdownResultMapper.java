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
import java.util.List;

public class MarkdownResultMapper implements ResultMapper {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public String toString(AnalysisResult analysisResult) {
        StringBuilder md = new StringBuilder();

        md.append("#### Общая информация\n\n");
        md.append(buildGeneralInfoTable(analysisResult));

        md.append("\n#### Размер ответа\n\n");
        md.append(buildResponseSizeTable(analysisResult.responseSizeInBytes()));

        md.append("\n#### Запрашиваемые ресурсы\n\n");
        md.append(buildResourceStatTable(analysisResult.resources()));

        md.append("\n#### Коды ответа\n\n");
        md.append(buildResponseCodeTable(analysisResult.responseCodes()));

        md.append("\n#### Количество запросов по датам\n\n");
        md.append(buildRequestsPerDateTable(analysisResult.requestsPerDate()));

        if (analysisResult.uniqueProtocols() != null && !analysisResult.uniqueProtocols().isEmpty()) {
            md.append("\n#### Используемые протоколы\n\n");
            md.append(buildProtocolsTable(analysisResult.uniqueProtocols()));
        }

        return md.toString();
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
                |              Метрика               |       Значение       |
                |:----------------------------------:|:--------------------:|
                |       Общее количество запросов    | %s |
                |          Начальная дата            | %s |
                |           Конечная дата            | %s |
                """.formatted(
            formatNumber(result.totalRequestsCount()),
            minDate != null ? minDate.format(DATE_FORMAT) : "-",
            maxDate != null ? maxDate.format(DATE_FORMAT) : "-"
        );
    }

    private String buildResponseSizeTable(ResponseSize size) {
        return """
                |           Метрика            |    Значение    |
                |:----------------------------:|:--------------:|
                |       Средний размер         | %s |
                |       Максимальный размер    | %s |
                | 95-й перцентиль (p95) размера| %s |
                """.formatted(
            formatBytes(size.average()),
            formatBytes(size.max()),
            formatBytes(size.p95())
        );
    }

    private String buildResourceStatTable(List<ResourceStat> resources) {
        if (resources == null || resources.isEmpty()) {
            return "| Ресурс | Количество |\n|:------:|-----------:|\n| —      | —          |\n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("| Ресурс | Количество |\n");
        sb.append("|:------:|-----------:|\n");

        resources.stream()
            .sorted((a, b) -> Integer.compare(b.totalRequestsCount(), a.totalRequestsCount()))
            .forEach(stat -> sb.append("| `%s` | %s |\n".formatted(
                escapePipe(stat.resource()),
                formatNumber(stat.totalRequestsCount())
            )));

        return sb.toString();
    }

    private String buildResponseCodeTable(List<ResponseCodeStat> codes) {
        if (codes == null || codes.isEmpty()) {
            return "| Код | Имя                  | Количество |\n|:---:|:--------------------:|-----------:|\n| —   | —                    | —          |\n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("| Код | Имя                    | Количество |\n");
        sb.append("|:---:|:----------------------:|-----------:|\n");

        codes.stream()
            .sorted((a, b) -> Integer.compare(b.totalResponsesCount(), a.totalResponsesCount()))
            .forEach(stat -> sb.append("| %d | %s | %s |\n".formatted(
                stat.code(),
                getHttpStatusName(stat.code()),
                formatNumber(stat.totalResponsesCount())
            )));

        return sb.toString();
    }

    private String buildRequestsPerDateTable(List<RequestPerDate> perDate) {
        if (perDate == null || perDate.isEmpty()) {
            return "| Дата       | Запросов |    %    |\n|:----------:|---------:|--------:|\n| —          | —        | —       |\n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("| Дата       | Запросов |    Доля    |\n");
        sb.append("|:----------:|---------:|-----------:|\n");

        perDate.stream()
            .sorted((a, b) -> a.date().compareTo(b.date()))
            .forEach(r -> sb.append("| %s | %s | %s%% |\n".formatted(
                r.date().format(DATE_FORMAT),
                formatNumber(r.totalRequestsCount()),
                r.totalRequestsPercentage()
                    .setScale(2, RoundingMode.HALF_UP)
                    .stripTrailingZeros()
            )));

        return sb.toString();
    }

    private String buildProtocolsTable(List<String> protocols) {
        String joined = String.join("`, `", protocols);
        return "**Протоколы:** `%s`".formatted(joined.isEmpty() ? "—" : joined);
    }

    private String formatNumber(int number) {
        return String.format("%,d", number).replace(',', '_');
    }

    private String formatBytes(BigDecimal bytes) {
        if (bytes == null || bytes.signum() == 0) return "0 b";
        return String.format("%,.0f b", bytes).replace(',', '_');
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
            default -> "Unknown";
        };
    }
}
