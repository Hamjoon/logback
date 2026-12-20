package ch.qos.logback.core.rolling.helper;

import java.util.zip.ZipEntry;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Compressor_computeZipEntry_2_Test {

    private Compressor compressor;

    private CompressionMode compressionMode;

    @BeforeEach
    void setupBeforeEach() {
        // The tests will set the appropriate CompressionMode explicitly.
        // A default mode is provided so that the field is never null.
        // fallback, will be overridden per test
        // <-- updated constant
        compressionMode = CompressionMode.GZ;
        compressor = new Compressor(compressionMode);
    }

    /**
     * Supplies the combinations of {@link CompressionMode}, input filename
     * and the expected ZipEntry name for the suffix‑handling tests.
     */
    static Stream<Arguments> provideSuffixHandlingCases() {
        return Stream.of(// ----- NONE -------------------------------------------------
        Arguments.of(CompressionMode.NONE, "log.txt", "log.txt"), Arguments.of(CompressionMode.NONE, "log.txt.gz", "log.txt.gz"), // ----- GZ -------------------------------------------------
        Arguments.of(CompressionMode.GZ, "log.txt.gz", "log.txt"), Arguments.of(CompressionMode.GZ, "log.txt", "log.txt"), // mixed suffix – only the outermost .gz should be stripped
        Arguments.of(CompressionMode.GZ, "log.txt.gz.zip", "log.txt.zip"), // ----- ZIP --------------------------------------------------
        Arguments.of(CompressionMode.ZIP, "log.txt.zip", "log.txt"), Arguments.of(CompressionMode.ZIP, "log.txt", "log.txt"), // mixed suffix – only the outermost .zip should be stripped
        Arguments.of(CompressionMode.ZIP, "log.txt.gz.zip", "log.txt.gz"));
    }

    /**
     * Verifies that for a GZIP compression mode the method strips the ".gz"
     * suffix from the supplied filename.
     */
    @Test
    @DisplayName("computeZipEntry strips .gz suffix when mode is GZIP")
    void computeZipEntryStripsGzSuffix() {
        // Arrange
        compressionMode = CompressionMode.GZ;
        compressor = new Compressor(compressionMode);
        String originalFileName = "app.log.gz";
        // Act
        ZipEntry zipEntry = compressor.computeZipEntry(originalFileName);
        // Assert
        String expectedName = Compressor.computeFileNameStrWithoutCompSuffix(originalFileName, compressionMode);
        assertEquals(expectedName, zipEntry.getName(), "ZipEntry name should be the original filename without the .gz suffix");
    }

    /**
     * Verifies that for a ZIP compression mode the method strips the ".zip"
     * suffix from the supplied filename.
     */
    @Test
    @DisplayName("computeZipEntry strips .zip suffix when mode is ZIP")
    void computeZipEntryStripsZipSuffix() {
        // Arrange
        compressionMode = CompressionMode.ZIP;
        compressor = new Compressor(compressionMode);
        String originalFileName = "app.log.zip";
        // Act
        ZipEntry zipEntry = compressor.computeZipEntry(originalFileName);
        // Assert
        String expectedName = Compressor.computeFileNameStrWithoutCompSuffix(originalFileName, compressionMode);
        assertEquals(expectedName, zipEntry.getName(), "ZipEntry name should be the original filename without the .zip suffix");
    }

    /**
     * Verifies that when the filename does not contain a known compression suffix,
     * the original filename is used unchanged.
     */
    @Test
    @DisplayName("computeZipEntry returns unchanged name when no suffix present")
    void computeZipEntryLeavesNameUntouchedWhenNoSuffix() {
        // Arrange
        // mode does not matter for this case
        compressionMode = CompressionMode.GZ;
        compressor = new Compressor(compressionMode);
        String originalFileName = "app.log";
        // Act
        ZipEntry zipEntry = compressor.computeZipEntry(originalFileName);
        // Assert
        String expectedName = Compressor.computeFileNameStrWithoutCompSuffix(originalFileName, compressionMode);
        assertEquals(expectedName, zipEntry.getName(), "ZipEntry name should be identical to the supplied filename when no suffix is present");
    }

    /**
     * Verifies that the method works correctly with a filename that contains multiple
     * dots and a compression suffix.
     */
    @Test
    @DisplayName("computeZipEntry handles complex filenames correctly")
    void computeZipEntryHandlesComplexFilenames() {
        // Arrange
        compressionMode = CompressionMode.ZIP;
        compressor = new Compressor(compressionMode);
        String originalFileName = "my.archive.2023-12-15.log.zip";
        // Act
        ZipEntry zipEntry = compressor.computeZipEntry(originalFileName);
        // Assert
        String expectedName = Compressor.computeFileNameStrWithoutCompSuffix(originalFileName, compressionMode);
        assertEquals(expectedName, zipEntry.getName(), "ZipEntry name should correctly strip only the final .zip suffix");
    }

    /**
     * Verifies that {@link Compressor#computeZipEntry(String)} returns a
     * {@link ZipEntry} whose name is the original filename with the appropriate
     * compression suffix removed (or left untouched when the mode does not
     * match).
     *
     * The expected name is calculated by delegating to the public static helper
     * {@link Compressor#computeFileNameStrWithoutCompSuffix(String, CompressionMode)}.
     */
    @ParameterizedTest(name = "{index} => mode={0}, filename={1}, expected={2}")
    @MethodSource("provideSuffixHandlingCases")
    void computeZipEntry_SuffixHandling(CompressionMode mode, String filename, String expectedName) {
        // Arrange
        compressor = new Compressor(mode);
        // Act
        ZipEntry zipEntry = compressor.computeZipEntry(filename);
        // Assert
        assertEquals(expectedName, zipEntry.getName(), () -> String.format("Mode %s, filename \"%s\" produced unexpected ZipEntry name", mode, filename));
    }

    @Test
    @DisplayName("computeZipEntry(null filename) throws NullPointerException")
    void computeZipEntry_NullFilename_throwsNPE() {
        compressor = new Compressor(CompressionMode.GZ);
        assertThrows(NullPointerException.class, () -> compressor.computeZipEntry((String) null), "Passing a null filename should result in NullPointerException");
    }

    @Test
    @DisplayName("computeZipEntry with null CompressionMode throws NullPointerException")
    void computeZipEntry_NullCompressionMode_throwsNPE() {
        // allowed by constructor, field becomes null
        compressor = new Compressor(null);
        assertThrows(NullPointerException.class, () -> compressor.computeZipEntry("log.txt"), "A null CompressionMode should cause NullPointerException when used");
    }

    /**
     * {@link ZipEntry} rejects certain names (empty, absolute paths,
     * back‑slashes). The compressor should propagate the {@link IllegalArgumentException}
     * thrown by the ZipEntry constructor.
     */
    @ParameterizedTest(name = "{index} => illegal filename=\"{0}\"")
    @ValueSource(strings = { "", "/absolute/path/log.txt", "log\\file.txt" })
    void computeZipEntry_InvalidFilename_throwsIllegalArgumentException(String filename) {
        compressor = new Compressor(CompressionMode.GZ);
        assertThrows(IllegalArgumentException.class, () -> compressor.computeZipEntry(filename), () -> "Filename \"" + filename + "\" should be considered illegal for a ZipEntry");
    }
}
