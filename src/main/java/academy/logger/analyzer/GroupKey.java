package academy.logger.analyzer;

import java.time.LocalDate;

public record GroupKey(String resource, Integer status, LocalDate date, String protocol) {}
