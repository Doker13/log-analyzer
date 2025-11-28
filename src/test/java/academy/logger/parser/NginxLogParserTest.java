package academy.logger.parser;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import java.util.regex.Matcher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NginxLogParserTest {

    private final NginxLogParser parser = new NginxLogParser();

    @Test
    @DisplayName("parseLine должен парсить корректную строку nginx-лога")
    void parseLine_shouldParseValidLog() {
        // Arrange
        String line =
                "93.180.71.3 - - [17/May/2015:08:05:32 +0000] " + "\"GET /downloads/product_1 HTTP/1.1\" 304 0 \"-\" "
                        + "\"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.21)\"";

        // Act
        Optional<Matcher> result = parser.parseLine(line);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().group(1)).isEqualTo("93.180.71.3");
        assertThat(result.get().group(4)).contains("GET /downloads/product_1 HTTP/1.1");
    }

    @Test
    @DisplayName("parseLine должен вернуть пустой Optional при некорректном формате")
    void parseLine_shouldReturnEmpty_whenInvalidFormat() {
        // Arrange
        String line = "this is invalid";

        // Act
        Optional<Matcher> result = parser.parseLine(line);

        // Assert
        assertThat(result).isEmpty();
    }
}
