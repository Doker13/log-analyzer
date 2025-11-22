package academy.logger.analyzer;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RequestPerDate(LocalDate date, int totalRequestsCount, BigDecimal totalRequestsPercentage) {}
