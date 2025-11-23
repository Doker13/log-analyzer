package academy.logger.parser;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Locale;
import java.util.regex.Matcher;

public class NginxLogMapper implements LogMapper {

    private static final DateTimeFormatter TIME_FORMATTER = new DateTimeFormatterBuilder()
        .appendPattern("d/MMM/yyyy:HH:mm:ss Z")
        .toFormatter(Locale.ENGLISH);

    public AccessLogEntry toEntry(Matcher m) {
        String remoteAddr = m.group(1);
        String remoteUser = dashToNull(m.group(2));
        OffsetDateTime timeLocal = OffsetDateTime.parse(m.group(3), TIME_FORMATTER);

        String requestRaw = m.group(4);
        String[] parts = requestRaw.split(" ");
        String method = parts.length > 0 ? parts[0] : null;
        String resource = parts.length > 1 ? parts[1] : null;
        String protocol = parts.length > 2 ? parts[2] : null;


        int status = Integer.parseInt(m.group(5));
        String bytesStr = m.group(6);
        long bytes = "-".equals(bytesStr) ? 0L : Long.parseLong(bytesStr);
        String referer = dashToNull(m.group(7));
        String userAgent = dashToNull(m.group(8));


        return new AccessLogEntry(
            remoteAddr,
            remoteUser,
            timeLocal,
            method,
            resource,
            protocol,
            status,
            bytes,
            referer,
            userAgent
        );
    }

    private String dashToNull(String s) {
        return "-".equals(s) ? null : s;
    }
}
