package academy.logger.parser;

import academy.logger.dto.AccessLogEntry;
import java.util.regex.Matcher;

public interface LogMapper {
    AccessLogEntry toEntry(Matcher m);
}
