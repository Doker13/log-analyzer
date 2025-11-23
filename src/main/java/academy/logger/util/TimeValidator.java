package academy.logger.util;

import java.time.LocalDateTime;

public class TimeValidator {

    public static void isValidTime(LocalDateTime from, LocalDateTime to) {
        if (from != null && to != null && (from.isAfter(to) || from.isEqual(to))) {
            throw new IllegalArgumentException("Invalid time: " + from + "cannot be greater than" + to);
        }
    }
}
