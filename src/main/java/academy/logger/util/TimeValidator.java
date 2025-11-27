package academy.logger.util;

import academy.logger.exception.UserInputException;
import java.time.LocalDateTime;

public class TimeValidator {

    public static void isValidTime(LocalDateTime from, LocalDateTime to) {
        if (from != null && to != null && (from.isAfter(to) || from.isEqual(to))) {
            throw new UserInputException("Invalid time: " + from + "cannot be greater than" + to);
        }
    }
}
