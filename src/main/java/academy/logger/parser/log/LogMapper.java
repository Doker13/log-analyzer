package academy.logger.parser.log;

import java.util.regex.Matcher;

public interface LogMapper {
    AccessLogEntry toEntry(Matcher m);
}
