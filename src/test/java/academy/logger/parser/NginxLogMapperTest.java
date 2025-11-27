package academy.logger.parser;

import static org.assertj.core.api.Assertions.assertThat;

import academy.logger.dto.AccessLogEntry;
import java.util.regex.Matcher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NginxLogMapperTest {

    private final NginxLogParser parser = new NginxLogParser();
    private final NginxLogMapper mapper = new NginxLogMapper();

    @Test
    @DisplayName("toEntry должен корректно преобразовать Matcher в AccessLogEntry")
    void toEntry_shouldMapCorrectly() {
        // Arrange
        String raw = "93.180.71.3 - user1 [17/May/2015:08:05:32 +0000] " + "\"POST /api/v1/test HTTP/2\" 200 123 "
                + "\"http://example.com\" \"CustomAgent\"";

        Matcher matcher = parser.parseLine(raw).orElseThrow();

        // Act
        AccessLogEntry entry = mapper.toEntry(matcher);

        // Assert
        assertThat(entry.remoteAddr()).isEqualTo("93.180.71.3");
        assertThat(entry.remoteUser()).isEqualTo("user1");
        assertThat(entry.method()).isEqualTo("POST");
        assertThat(entry.resource()).isEqualTo("/api/v1/test");
        assertThat(entry.protocol()).isEqualTo("HTTP/2");
        assertThat(entry.status()).isEqualTo(200);
        assertThat(entry.bodyBytesSent()).isEqualTo(123);
        assertThat(entry.httpReferer()).isEqualTo("http://example.com");
        assertThat(entry.httpUserAgent()).isEqualTo("CustomAgent");
    }

    @Test
    @DisplayName("toEntry должен корректно обрабатывать '-' в user, referer, userAgent")
    void toEntry_shouldHandleDashAsNull() {
        // Arrange
        String raw = "10.0.0.1 - - [17/May/2015:08:05:32 +0000] \"GET /test HTTP/1.1\" 404 0 \"-\" \"-\"";

        Matcher matcher = parser.parseLine(raw).orElseThrow();

        // Act
        AccessLogEntry entry = mapper.toEntry(matcher);

        // Assert
        assertThat(entry.remoteUser()).isNull();
        assertThat(entry.httpReferer()).isNull();
        assertThat(entry.httpUserAgent()).isNull();
    }
}
