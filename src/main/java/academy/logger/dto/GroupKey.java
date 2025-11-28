package academy.logger.dto;

import java.time.LocalDate;

public record GroupKey(String resource, Integer status, LocalDate date, String protocol) {}
