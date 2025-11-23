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

public class MarkdownResultMapper implements ResultMapper {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final String LS = System.lineSeparator();

    public String toString(AnalysisResult analysisResult) {
        StringBuilder md = new StringBuilder();

        md.append("#### Общая информация").append(LS).append(LS);
        md.append(buildGeneralInfoTable(analysisResult));

        md.append(LS).append("#### Размер ответа").append(LS).append(LS);
        md.append(buildResponseSizeTable(analysisResult.responseSizeInBytes()));

        md.append(LS).append("#### Запрашиваемые ресурсы").append(LS).append(LS);
        md.append(buildResourceStatTable(analysisResult.resources()));

        md.append(LS).append("#### Коды ответа").append(LS).append(LS);
        md.append(buildResponseCodeTable(analysisResult.responseCodes()));

        md.append(LS).append("#### Количество запросов по датам").append(LS).append(LS);
        md.append(buildRequestsPerDateTable(analysisResult.requestsPerDate()));

        if (analysisResult.uniqueProtocols() != null
                && !analysisResult.uniqueProtocols().isEmpty()) {
            md.append(LS).append("#### Используемые протоколы").append(LS).append(LS);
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

        String start = minDate != null ? minDate.format(DATE_FORMAT) : "-";
        String end = maxDate != null ? maxDate.format(DATE_FORMAT) : "-";

        return String.format(
                "|              Метрика               |       Значение       |%n"
                        + "|:----------------------------------:|:--------------------:|%n"
                        + "|       Общее количество запросов    | %s |%n"
                        + "|          Начальная дата            | %s |%n"
                        + "|           Конечная дата            | %s |%n",
                formatNumber(result.totalRequestsCount()), start, end);
    }

    private String buildResponseSizeTable(ResponseSize size) {
        return String.format(
                "|           Метрика            |    Значение    |%n"
                        + "|:----------------------------:|:--------------:|%n"
                        + "|       Средний размер         | %s |%n"
                        + "|       Максимальный размер    | %s |%n"
                        + "| 95-й перцентиль (p95) размера| %s |%n",
                formatBytes(size.average()), formatBytes(size.max()), formatBytes(size.p95()));
    }

    private String buildResourceStatTable(List<ResourceStat> resources) {
        if (resources == null || resources.isEmpty()) {
            return "| Ресурс | Количество |%n|:------:|-----------:|%n| —      | —          |%n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("| Ресурс | Количество |").append(LS);
        sb.append("|:------:|-----------:|").append(LS);

        resources.stream()
                .sorted((a, b) -> Integer.compare(b.totalRequestsCount(), a.totalRequestsCount()))
                .forEach(stat -> sb.append(String.format(
                        "| `%s` | %s |%n", escapePipe(stat.resource()), formatNumber(stat.totalRequestsCount()))));

        return sb.toString();
    }

    private String buildResponseCodeTable(List<ResponseCodeStat> codes) {
        if (codes == null || codes.isEmpty()) {
            return "| Код | Имя                  | Количество |%n|:---:|:--------------------:|-----------:|%n| —   | —                    | —          |%n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("| Код | Имя                    | Количество |").append(LS);
        sb.append("|:---:|:----------------------:|-----------:|").append(LS);

        codes.stream()
                .sorted((a, b) -> Integer.compare(b.totalResponsesCount(), a.totalResponsesCount()))
                .forEach(stat -> sb.append(String.format(
                        "| %d | %s | %s |%n",
                        stat.code(), HttpStatus.getName(stat.code()), formatNumber(stat.totalResponsesCount()))));

        return sb.toString();
    }

    private String buildRequestsPerDateTable(List<RequestPerDate> perDate) {
        if (perDate == null || perDate.isEmpty()) {
            return "| Дата       | Запросов |    Доля    |%n|:----------:|---------:|-----------:|%n| —          | —        | —          |%n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("| Дата       | Запросов |    Доля    |").append(LS);
        sb.append("|:----------:|---------:|-----------:|").append(LS);

        perDate.stream()
                .sorted(Comparator.comparing(RequestPerDate::date))
                .forEach(r -> sb.append(String.format(
                        "| %s | %s | %s%% |%n",
                        r.date().format(DATE_FORMAT),
                        formatNumber(r.totalRequestsCount()),
                        r.totalRequestsPercentage()
                                .setScale(2, RoundingMode.HALF_UP)
                                .stripTrailingZeros())));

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
}
