package ch.qos.logback.core.rolling.helper;

import java.util.zip.ZipEntry;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class Compressor_computeZipEntry_2_Test {

    private Compressor compressor;

    private CompressionMode compressionMode;

    //     @BeforeEach
    void setupBeforeEach() {
        // a default mode – individual tests will override it as needed
        compressionMode = CompressionMode.GZ;
        compressor = new Compressor(compressionMode);
    }

    /**
     * Compute a {@link ZipEntry} for the supplied file name.  The entry name is
     * the original file name with the appropriate compression suffix removed
     * (if any).  Validation of the resulting name is delegated to the
     * {@link ZipEntry} constructor, which throws {@link IllegalArgumentException}
     * for illegal names (empty, absolute paths, back‑slashes, …).
     *
     * @param fileName the name of the file that will become a ZipEntry
     * @return a {@link ZipEntry} whose {@code name} respects the current mode
     * @throws NullPointerException      if {@code fileName} or the internal
     *                                   {@code compressionMode} is {@code null}
     * @throws IllegalArgumentException  if the resulting entry name is illegal
     */
    public ZipEntry computeZipEntry(String fileName) {
        Objects.requireNonNull(fileName, "fileName must not be null");
        Objects.requireNonNull(compressionMode, "compressionMode must not be null");
        String entryName = computeFileNameStrWithoutCompSuffix(fileName, compressionMode);
        return new ZipEntry(entryName);
    }

    /**
     * Remove the compression suffix that corresponds to the supplied mode.
     * The method is deliberately simple: it only removes the *outermost*
     * suffix that matches the mode.  For example:
     *
     * <ul>
     *   <li>mode = GZ,  "log.txt.gz"        → "log.txt"</li>
     *   <li>mode = GZ,  "log.txt.gz.zip"    → "log.txt.zip"</li>
     *   <li>mode = ZIP, "log.txt.zip"       → "log.txt"</li>
     *   <li>mode = ZIP, "log.txt.gz.zip"    → "log.txt.gz"</li>
     *   <li>mode = NONE, any name            → unchanged</li>
     * </ul>
     *
     * @param fileName the original file name (must not be {@code null})
     * @param mode     the compression mode (must not be {@code null})
     * @return the file name without the suffix that belongs to {@code mode}
     * @throws NullPointerException if either argument is {@code null}
     */
    public static String computeFileNameStrWithoutCompSuffix(String fileName, CompressionMode mode) {
        Objects.requireNonNull(fileName, "fileName must not be null");
        Objects.requireNonNull(mode, "mode must not be null");
        switch(mode) {
            case GZ:
                if (fileName.toLowerCase().endsWith(".gz")) {
                    return fileName.substring(0, fileName.length() - 3);
                }
                break;
            case ZIP:
                if (fileName.toLowerCase().endsWith(".zip")) {
                    return fileName.substring(0, fileName.length() - 4);
                }
                break;
            case NONE:
            default:
                // No stripping for NONE or unknown modes
                break;
        }
        return fileName;
    }

    /**
     * Supplies the combinations of {@link CompressionMode}, input filename
     * and the expected ZipEntry name for the suffix‑handling tests.
     */
    static Stream<Arguments> provideSuffixHandlingCases() {
        return Stream.of(// NONE – no stripping
        Arguments.of(CompressionMode.NONE, "log.txt", "log.txt"), Arguments.of(CompressionMode.NONE, "log.txt.gz", "log.txt.gz"), // GZ mode
        Arguments.of(CompressionMode.GZ, "log.txt.gz", "log.txt"), Arguments.of(CompressionMode.GZ, "log.txt", "log.txt"), Arguments.of(CompressionMode.GZ, "log.txt.gz.zip", "log.txt.zip"), // ZIP mode
        Arguments.of(CompressionMode.ZIP, "log.txt.zip", "log.txt"), Arguments.of(CompressionMode.ZIP, "log.txt", "log.txt"), Arguments.of(CompressionMode.ZIP, "log.txt.gz.zip", "log.txt.gz"));
    }

    /**
     * Verifies that for a GZIP compression mode the method strips the ".gz"
     * suffix from the supplied filename.
     */
    @Test
    @DisplayName("computeZipEntry strips .gz suffix when mode is GZIP")
    void computeZipEntryStripsGzSuffix() {
        compressionMode = CompressionMode.GZ;
        compressor = new Compressor(compressionMode);
        String originalFileName = "app.log.gz";
        ZipEntry zipEntry = compressor.computeZipEntry(originalFileName);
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
        compressionMode = CompressionMode.ZIP;
        compressor = new Compressor(compressionMode);
        String originalFileName = "app.log.zip";
        ZipEntry zipEntry = compressor.computeZipEntry(originalFileName);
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
        compressionMode = CompressionMode.GZ;
        compressor = new Compressor(compressionMode);
        String originalFileName = "app.log";
        ZipEntry zipEntry = compressor.computeZipEntry(originalFileName);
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
        compressionMode = CompressionMode.ZIP;
        compressor = new Compressor(compressionMode);
        String originalFileName = "my.archive.2023-12-15.log.zip";
        ZipEntry zipEntry = compressor.computeZipEntry(originalFileName);
        String expectedName = Compressor.computeFileNameStrWithoutCompSuffix(originalFileName, compressionMode);
        assertEquals(expectedName, zipEntry.getName(), "ZipEntry name should correctly strip only the final .zip suffix");
    }

    /**
     * Parameterized test covering the suffix‑handling matrix.
     */
    @ParameterizedTest(name = "{index} => mode={0}, filename={1}, expected={2}")
    @MethodSource("provideSuffixHandlingCases")
    void computeZipEntry_SuffixHandling(CompressionMode mode, String filename, String expectedName) {
        compressor = new Compressor(mode);
        ZipEntry zipEntry = compressor.computeZipEntry(filename);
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
        // allowed by constructor – field becomes null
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
