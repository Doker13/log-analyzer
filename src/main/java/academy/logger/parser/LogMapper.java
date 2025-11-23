package academy.logger.parser;

import java.util.regex.Matcher;

public interface LogMapper {
    AccessLogEntry toEntry(Matcher m);
}
