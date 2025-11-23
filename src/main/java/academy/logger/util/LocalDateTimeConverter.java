package academy.logger.util;

import org.jetbrains.annotations.NotNull;
import picocli.CommandLine;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class LocalDateTimeConverter implements CommandLine.ITypeConverter<LocalDateTime> {

    private static final DateTimeFormatter[] FORMATTERS = {
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
        DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm"),
        DateTimeFormatter.ofPattern("yyyy.MM.dd"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd"),

        DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd"),

        new DateTimeFormatterBuilder()
            .appendPattern("yyyy")
            .appendOptional(DateTimeFormatter.ofPattern("-MM-dd"))
            .appendOptional(DateTimeFormatter.ofPattern(".MM.dd"))
            .appendOptional(DateTimeFormatter.ofPattern("/MM/dd"))
            .optionalStart()
            .appendLiteral(' ')
            .appendPattern("HH:mm[:ss]")
            .optionalEnd()
            .toFormatter(Locale.ROOT),

        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm[:ss]"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    };

    @Override
    public LocalDateTime convert(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new CommandLine.TypeConversionException("Date cannot be empty");
        }

        String input = value.trim();

        for (DateTimeFormatter formatter : FORMATTERS) {
            try {
                Object parsed = formatter.parseBest(
                    input,
                    LocalDateTime::from,
                    LocalDate::from
                );
                if (parsed instanceof LocalDateTime ldt) {
                    return ldt;
                } else if (parsed instanceof LocalDate ld) {
                    return ld.atStartOfDay();
                }
            } catch (DateTimeParseException _) { }
        }

        throw new CommandLine.TypeConversionException("Unable to parse date: '" + input);
    }
}
