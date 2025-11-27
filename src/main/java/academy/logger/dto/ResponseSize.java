package academy.logger.dto;

import java.math.BigDecimal;

public record ResponseSize(BigDecimal average, BigDecimal max, BigDecimal p95) {}
