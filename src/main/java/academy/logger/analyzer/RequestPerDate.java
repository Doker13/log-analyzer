package academy.logger.analyzer;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;

public record RequestPerDate(
        LocalDate date, DayOfWeek weekday, int totalRequestsCount, BigDecimal totalRequestsPercentage) {}
