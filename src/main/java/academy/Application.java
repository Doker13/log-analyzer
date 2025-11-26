package academy;

import academy.logger.IO.reader.FileReaderService;
import academy.logger.IO.writer.FileWriterService;
import academy.logger.IO.writer.FormatType;
import academy.logger.analyzer.AnalysisResult;
import academy.logger.analyzer.LogAnalysisService;
import academy.logger.parser.AccessLogEntry;
import academy.logger.parser.LogParserService;
import academy.logger.render.AsciiDocResultMapper;
import academy.logger.render.JSONResultMapper;
import academy.logger.render.MarkdownResultMapper;
import academy.logger.render.ResultMapper;
import academy.logger.render.ResultRenderService;
import academy.logger.util.LocalDateTimeConverter;
import academy.logger.util.TimeValidator;
import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import picocli.CommandLine;

@CommandLine.Command(
        name = "nginx-logs-analyzer",
        version = "1.0",
        mixinStandardHelpOptions = true,
        description = "Nginx logs analyzer CLI application.")
public class Application implements Runnable {

    private static final String UNDEFINED_PARAMETER = "undefined";

    private final FileReaderService fileReader = new FileReaderService();
    private final FileWriterService fileWriter = new FileWriterService();
    private final LogParserService logParser = new LogParserService();
    private final LogAnalysisService logAnalysis = new LogAnalysisService();

    public static void main(String[] args) {
        // Логирование входных параметров для проверки работоспособности black-box тестов
        // debugArgs(Arrays.asList(args));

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
                String resultStr = resultRender.toString(analysisResult);
                fileWriter.write(resultStr, outputPath, format);
            }
        } catch (IllegalArgumentException | FileNotFoundException e) {
            System.err.println("Invalid data: " + e.getMessage());
            System.exit(2);
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            System.exit(1);
        }
        System.exit(0);
    }

    @Deprecated(forRemoval = true)
    private static void debugArgs(List<String> args) {
        var argsPerParam = getArgumentsPerParameter(args);
        System.out.printf("Входные параметры программы: %s%n", argsPerParam);

        logPaths("Пути к лог-файлам", argsPerParam, "p", "path");
        logPaths("Пути к отчетам", argsPerParam, "o", "output");
    }

    private static Map<String, List<String>> getArgumentsPerParameter(List<String> args) {
        var argsPerParameter = new HashMap<String, List<String>>();
        argsPerParameter.put(UNDEFINED_PARAMETER, new ArrayList<>());

        var queue = new ArrayDeque<>(args);
        String currentParameter = null;
        while (!queue.isEmpty()) {
            var element = queue.removeFirst();
            if (element.startsWith("-")) {
                currentParameter = element.startsWith("--") ? element.substring(2) : element.substring(1);
                argsPerParameter.putIfAbsent(currentParameter, new ArrayList<>());
            } else {
                argsPerParameter
                        .get(Optional.ofNullable(currentParameter).orElse(UNDEFINED_PARAMETER))
                        .add(element);
            }
        }

        return argsPerParameter;
    }

    private static void logPaths(String description, Map<String, List<String>> argsPerParam, String... params) {
        var paths = new ArrayList<String>();
        for (var param : params) {
            paths.addAll(argsPerParam.getOrDefault(param, List.of()));
        }
        System.out.printf(
                "%s: %s%n",
                description,
                paths.stream()
                        .map(it -> it.contains("*")
                                ? "glob: " + it
                                : "path: %s, exists: %s".formatted(it, Files.exists(Path.of(it))))
                        .collect(Collectors.joining(";")));
    }
}
