package academy.logger.analyzer;

import java.math.BigDecimal;

public record ResponseSize(BigDecimal average, BigDecimal max, BigDecimal p95) {}
