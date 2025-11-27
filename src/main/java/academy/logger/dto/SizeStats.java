package academy.logger.dto;

import java.math.BigDecimal;

public record SizeStats(int total, long max, BigDecimal average, BigDecimal p95) {}
