package academy.logger.render;

import academy.logger.io.writer.FormatType;

public class ResultMapperFactory {

    public static ResultMapper createResultMapper(FormatType type) {
        return switch (type) {
            case JSON -> new JSONResultMapper();
            case ASCII_DOC -> new AsciiDocResultMapper();
            case MARKDOWN -> new MarkdownResultMapper();
        };
    }
}
