package academy.logger.parser;

import java.util.Optional;
import java.util.regex.Matcher;

public interface LogParser {
    Optional<Matcher> parseLine(String line);
}
