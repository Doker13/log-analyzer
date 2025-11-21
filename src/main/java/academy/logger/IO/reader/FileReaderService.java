package academy.logger.IO.reader;

import academy.logger.IO.PathResolver;
import academy.logger.IO.ResolvedPath;
import org.jetbrains.annotations.NotNull;
import java.io.IOException;
import java.util.List;

public class FileReaderService {

    private final PathResolver pathResolver;
    private final FileFormatValidator formatValidator;
    private final FileContentReader localReader;
    private final FileContentReader remoteReader;

    public FileReaderService() {
        this.pathResolver = new PathResolver();
        this.formatValidator = new FileFormatValidator();
        this.localReader = new LocalFileReader();
        this.remoteReader = new RemoteFileReader();
    }

    public List<String> read(@NotNull String path) throws IOException {
        List<ResolvedPath> resolved = pathResolver.resolve(path);
        if (resolved.isEmpty()) {
            throw new IOException("File not found: " + path);
        }

        for (ResolvedPath rp : resolved) {
            formatValidator.validate(rp.path());
        }

        ResolvedPath rp = resolved.getFirst();

        if (rp.type() == ResolvedPath.Type.REMOTE) {
            return remoteReader.read(rp.path());
        } else {
            return localReader.read(rp.path());
        }
    }
}
