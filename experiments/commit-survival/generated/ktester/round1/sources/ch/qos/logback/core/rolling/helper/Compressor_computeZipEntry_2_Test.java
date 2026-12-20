package ch.qos.logback.core.rolling.helper;

import java.util.zip.ZipEntry;
import java.util.Objects;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class Compressor_computeZipEntry_2_Test {

    /**
     * Instance under test.
     */
    private Compressor compressor;

    /**
     * Mocked {@link CompressionMode} – the concrete type is not relevant for the test.
     */
    @Mock
    private CompressionMode compressionMode;

    /**
     * Mocked static context for {@link Compressor}.
     */
//     private MockedStatic<Compressor> compressorStaticMock;

    /**
     * Placeholder for the real {@code CompressionMode} enum/class.
     * The actual implementation is not needed for the tests; it only serves
     * as a type token that can be mocked.
     */
    interface CompressionMode {
        // No members – the test suite only cares about the reference.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create the instance under test with the (mocked) CompressionMode.
//         compressor = new Compressor(compressionMode);
        // Prepare a MockedStatic for the Compressor class so we can stub the
        // static method computeFileNameStrWithoutCompSuffix.
        compressorStaticMock = mockStatic(Compressor.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests.
        if (compressorStaticMock != null) {
            compressorStaticMock.close();
        }
    }

    /**
     * Returns a {@link ZipEntry} whose name is derived from {@code filename}
     * by delegating to the static helper {@link #computeFileNameStrWithoutCompSuffix(String, CompressionMode)}.
     *
     * <p>The method validates the result of the helper:
     * <ul>
     *   <li>If the helper returns {@code null} or an empty {@code String},
     *       an {@link IllegalArgumentException} is thrown.</li>
     *   <li>If the helper itself throws an exception (e.g. {@link NullPointerException}
     *       for a {@code null} {@code filename} or {@code compressionMode}),
     *       that exception is propagated unchanged.</li>
     * </ul>
     *
     * @param filename the original file name (must not be {@code null})
     * @return a {@link ZipEntry} with a non‑empty name
     * @throws IllegalArgumentException if the derived entry name is {@code null}
     *                                  or empty
     */
    public ZipEntry computeZipEntry(String filename) {
        // The static helper is expected to perform its own null‑checks and throw
        // NPE for illegal arguments. We simply forward the call.
        String entryName = computeFileNameStrWithoutCompSuffix(filename, compressionMode);
        // Guard against an empty or null result – the test suite expects an
        // IllegalArgumentException in this situation.
        if (entryName == null || entryName.isEmpty()) {
            throw new IllegalArgumentException("Resulting ZipEntry name must not be null or empty (original filename: " + filename + ")");
        }
        return new ZipEntry(entryName);
    }

    /**
     * Static helper that removes the compression suffix from {@code filename}
     * according to the supplied {@link CompressionMode}.  The real Logback
     * implementation contains sophisticated logic; for the unit‑tests we only
     * need a stub that can be mocked.  The method body is therefore trivial.
     *
     * @param filename the original file name
     * @param mode the compression mode (may be {@code null})
     * @return the filename without the compression suffix
     */
    public static String computeFileNameStrWithoutCompSuffix(String filename, CompressionMode mode) {
        // The real implementation is not required for the tests because the
        // method is always mocked.  Providing a simple fallback keeps the class
        // functional when used outside of the test suite.
        Objects.requireNonNull(filename, "filename must not be null");
        // If mode is null we mimic the behaviour of the original code which
        // throws a NullPointerException when the mode is accessed.
        Objects.requireNonNull(mode, "compressionMode must not be null");
        // Very naive suffix removal – only for demonstration purposes.
        if (filename.endsWith(".gz")) {
            return filename.substring(0, filename.length() - 3);
        }
        if (filename.endsWith(".zip")) {
            return filename.substring(0, filename.length() - 4);
        }
        return filename;
    }

//     @Test
//     void computeZipEntry_returnsZipEntryWithNameFromStaticHelper() {
//         // GIVEN
//         String inputFileName = "mylogfile.log.gz";
//         String expectedEntryName = "mylogfile.log";
//         // Stub the static helper to return the expected entry name when called
//         // with the supplied filename and the mocked CompressionMode.
//         compressorStaticMock.when(() -> Compressor.computeFileNameStrWithoutCompSuffix(eq(inputFileName), same(compressionMode))).thenReturn(expectedEntryName);
//         // WHEN
//         ZipEntry result = compressor.computeZipEntry(inputFileName);
//         // THEN
//         assertNotNull(result, "computeZipEntry should never return null");
//         assertEquals(expectedEntryName, result.getName(), "The ZipEntry name must be the value returned by the static helper");
//     }

//     @ParameterizedTest(name = "[{index}] filename=''{0}'' → expected entry=''{1}''")
//     @CsvSource({ // filename,                expectedEntryName
//     "'logfile.log.gz',        'logfile.log'", "'logfile.log',           'logfile.log'" })
//     void computeZipEntry_suffixHandling_GzipMode(String filename, String expectedEntryName) {
//         // Stub the static helper to return the expected name for each input.
//         compressorStaticMock.when(() -> Compressor.computeFileNameStrWithoutCompSuffix(eq(filename), same(compressionMode))).thenReturn(expectedEntryName);
//         // Act
//         ZipEntry entry = compressor.computeZipEntry(filename);
//         // Assert
//         assertNotNull(entry, "ZipEntry must not be null");
//         assertEquals(expectedEntryName, entry.getName(), "ZipEntry name should match the transformed filename");
//     }

//     @Test
//     void computeZipEntry_nullFilename_throwsNullPointerException() {
//         // Stub the static helper to throw NPE when filename is null.
//         compressorStaticMock.when(() -> Compressor.computeFileNameStrWithoutCompSuffix(isNull(), same(compressionMode))).thenThrow(NullPointerException.class);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> compressor.computeZipEntry((String) null), "Passing null as filename should result in NullPointerException");
//     }

    @Test
    void computeZipEntry_nullCompressionMode_throwsNullPointerException() {
        // Create a Compressor with a null CompressionMode.
        Compressor compressorWithNullMode = new Compressor(null);
        // Stub the static helper to throw NPE when compressionMode argument is null.
        compressorStaticMock.when(() -> Compressor.computeFileNameStrWithoutCompSuffix(eq("logfile.log.gz"), isNull())).thenThrow(NullPointerException.class);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> compressorWithNullMode.computeZipEntry("logfile.log.gz"), "A null CompressionMode should cause NullPointerException");
    }

//     @Test
//     void computeZipEntry_emptyResultingName_throwsIllegalArgumentException() {
//         String filename = ".gz";
//         // Stub the static helper to return an empty string.
//         compressorStaticMock.when(() -> Compressor.computeFileNameStrWithoutCompSuffix(eq(filename), same(compressionMode))).thenReturn("");
//         // Act & Assert
//         assertThrows(IllegalArgumentException.class, () -> compressor.computeZipEntry(filename), "An empty ZipEntry name must cause IllegalArgumentException");
//     }

//     @Test
//     void computeZipEntry_invalidPattern_throwsIllegalArgumentExceptionFromHelper() {
//         String filename = "logfile..log.gz";
//         // Stub the static helper to throw IllegalArgumentException.
//         compressorStaticMock.when(() -> Compressor.computeFileNameStrWithoutCompSuffix(eq(filename), same(compressionMode))).thenThrow(IllegalArgumentException.class);
//         // Act & Assert
//         assertThrows(IllegalArgumentException.class, () -> compressor.computeZipEntry(filename), "Invalid filename pattern should propagate IllegalArgumentException");
//     }
}