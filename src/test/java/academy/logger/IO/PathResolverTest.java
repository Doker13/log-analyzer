package academy.logger.IO;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PathResolverTest {

    private final PathResolver resolver = new PathResolver();

    @Test
    @DisplayName("resolve должен вернуть локальный файл при прямом пути")
    void resolve_shouldReturnLocalFile_whenDirectPath(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path file = tempDir.resolve("example.log");
        Files.writeString(file, "test");

        // Act
        List<ResolvedPath> result = resolver.resolve(file.toString());

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().type()).isEqualTo(ResolvedPath.Type.LOCAL);
        assertThat(result.getFirst().path()).isEqualTo(file.toString());
    }

    @Test
    @DisplayName("resolve должен вернуть локальные файлы при glob паттерне")
    void resolve_shouldReturnLocalFiles_whenGlob(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path file1 = tempDir.resolve("a.log");
        Path file2 = tempDir.resolve("b.log");
        Files.writeString(file1, "1");
        Files.writeString(file2, "2");

        String pattern = tempDir.resolve("*.log").toString();

        // Act
        List<ResolvedPath> result = resolver.resolve(pattern);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).extracting(ResolvedPath::path)
            .containsExactlyInAnyOrder(file1.toString(), file2.toString());
    }

    @Test
    @DisplayName("resolve должен вернуть remote при URL")
    void resolve_shouldReturnRemote_whenUrl() throws IOException {
        // Arrange
        String url = "https://example.com/file.log";

        // Act
        List<ResolvedPath> result = resolver.resolve(url);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().type()).isEqualTo(ResolvedPath.Type.REMOTE);
        assertThat(result.getFirst().path()).isEqualTo(url);
    }

    @Test
    @DisplayName("resolveForSave должен вернуть локальный путь если файл не существует")
    void resolveForSave_shouldReturnLocalPath_whenFileDoesNotExist(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path newFile = tempDir.resolve("new.log");

        // Act
        ResolvedPath result = resolver.resolveForSave(newFile.toString());

        // Assert
        assertThat(result.type()).isEqualTo(ResolvedPath.Type.LOCAL);
        assertThat(result.path()).isEqualTo(newFile.toString());
    }

    @Test
    @DisplayName("resolveForSave должен вернуть remote путь для URL")
    void resolveForSave_shouldReturnRemotePath_whenUrl() throws IOException {
        // Arrange
        String url = "https://example.com/save.log";

        // Act
        ResolvedPath result = resolver.resolveForSave(url);

        // Assert
        assertThat(result.type()).isEqualTo(ResolvedPath.Type.REMOTE);
        assertThat(result.path()).isEqualTo(url);
    }

    @Test
    @DisplayName("resolveForSave должен выбросить исключение при glob")
    void resolveForSave_shouldThrow_whenGlob() {
        // Arrange
        String glob = "*.log";

        // Act & Assert
        assertThatThrownBy(() -> resolver.resolveForSave(glob))
            .isInstanceOf(IOException.class)
            .hasMessageContaining("glob");
    }

    @Test
    @DisplayName("resolveForSave должен выбросить исключение если файл уже существует")
    void resolveForSave_shouldThrow_whenFileExists(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path file = tempDir.resolve("existing.log");
        Files.writeString(file, "data");

        // Act & Assert
        assertThatThrownBy(() -> resolver.resolveForSave(file.toString()))
            .isInstanceOf(IOException.class)
            .hasMessageContaining("exists");
    }

    @Test
    @DisplayName("resolve должен выбросить исключение при недоступной директории")
    void resolve_shouldThrow_whenDirectoryNotAccessible(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path dir = tempDir.resolve("to_delete");
        Files.createDirectory(dir);
        String pattern = dir.resolve("*.log").toString();
        Files.delete(dir);

        // Act & Assert
        assertThatThrownBy(() -> resolver.resolve(pattern))
            .isInstanceOf(IOException.class);
    }


    @Test
    @DisplayName("isRemote должен корректно определять URL")
    void resolver_shouldDetectRemoteUrl() throws IOException {
        // Arrange
        String url = "https://example.com";

        // Act
        List<ResolvedPath> result = resolver.resolve(url);

        // Assert
        assertThat(result.getFirst().type()).isEqualTo(ResolvedPath.Type.REMOTE);
    }
}
