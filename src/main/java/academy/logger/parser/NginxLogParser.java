package academy.logger.parser;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NginxLogParser implements LogParser {
    private static final Pattern LINE_PATTERN =
            Pattern.compile("^(\\S+) - (\\S+) \\[([^]]+)] \"([^\"]*)\" (\\d{3}) (\\d+|-) \"([^\"]*)\" \"([^\"]*)\"$");

    @Override
    public Optional<Matcher> parseLine(String line) {
        Matcher m = LINE_PATTERN.matcher(line);
        return m.matches() ? Optional.of(m) : Optional.empty();
    }
}
