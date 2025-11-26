package academy.logger.analyzer;

import java.math.BigDecimal;

public record SizeStats(int total, long max, BigDecimal average, BigDecimal p95) {}
