package academy;

import academy.logger.analyzer.LogAnalysisService;
import academy.logger.dto.AccessLogEntry;
import academy.logger.dto.AnalysisResult;
import academy.logger.exception.InternalErrorException;
import academy.logger.exception.UserInputException;
import academy.logger.io.reader.FileReaderService;
import academy.logger.io.writer.FileWriterService;
import academy.logger.io.writer.FormatType;
import academy.logger.parser.LogParserService;
import academy.logger.render.AsciiDocResultMapper;
import academy.logger.render.JSONResultMapper;
import academy.logger.render.MarkdownResultMapper;
import academy.logger.render.ResultMapper;
import academy.logger.render.ResultRenderService;
import academy.logger.util.LocalDateTimeConverter;
import academy.logger.util.TimeValidator;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;

@CommandLine.Command(
        name = "nginx-logs-analyzer",
        version = "1.0",
        mixinStandardHelpOptions = true,
        description = "Nginx logs analyzer CLI application.")
public class Application implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(Application.class);
    private final FileReaderService fileReader = new FileReaderService();
    private final FileWriterService fileWriter = new FileWriterService();
    private final LogParserService logParser = new LogParserService();
    private final LogAnalysisService logAnalysis = new LogAnalysisService();

    public static void main(String[] args) {
        CommandLine cmd = new CommandLine(new Application());
        cmd.setCaseInsensitiveEnumValuesAllowed(true);

        int exit = cmd.execute(args);
        System.exit(exit);
    }

    @CommandLine.Option(
            names = {"-p", "--path"},
            required = true,
            description = "Path to file (Remote or local)",
            split = ",")
    private List<String> inputPath;

    @CommandLine.Option(
            names = {"-o", "--output"},
            required = true,
            description = "Path output to file")
    private String outputPath;

    @CommandLine.Option(
            names = {"-fmt", "--format"},
            required = true,
            description = "Output file format")
    private FormatType format;

    @CommandLine.Option(
            names = {"-f", "--from"},
            description = "From date",
            converter = LocalDateTimeConverter.class)
    private LocalDateTime from;

    @CommandLine.Option(
            names = {"-t", "--to"},
            description = "To date",
            converter = LocalDateTimeConverter.class)
    private LocalDateTime to;

    @Override
    public void run() {
        ResultMapper resultMapper = null;
        switch (format) {
            case ASCII_DOC -> resultMapper = new AsciiDocResultMapper();
            case MARKDOWN -> resultMapper = new MarkdownResultMapper();
            case JSON -> resultMapper = new JSONResultMapper();
        }
        ResultRenderService resultRender = new ResultRenderService(resultMapper);

        try {
            TimeValidator.isValidTime(from, to);
            Map<String, Stream<String>> input = fileReader.read(inputPath);
            try (Stream<AccessLogEntry> logEntries = logParser.parse(input, from, to)) {
                AnalysisResult analysisResult =
                        logAnalysis.analyze(logEntries, input.keySet().stream().toList());
                String resultStr = resultRender.serialize(analysisResult);
                fileWriter.write(resultStr, outputPath, format);
            }
        } catch (UserInputException e) {
            System.err.println("Invalid data: " + e.getMessage());
            log.error("Invalid data: {}", e.getMessage());
            System.exit(2);
        } catch (InternalErrorException e) {
            System.err.println("Unexpected error: " + e.getMessage());
            log.error("Unexpected error: {}", e.getMessage());
            System.exit(1);
        }
        System.exit(0);
    }
}
