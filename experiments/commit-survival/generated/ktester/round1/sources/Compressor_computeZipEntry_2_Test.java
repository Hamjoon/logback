package ch.qos.logback.core.rolling.helper;

import java.util.zip.ZipEntry;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
    private MockedStatic<Compressor> compressorStaticMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create the instance under test with the (mocked) CompressionMode.
        compressor = new Compressor(compressionMode);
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

    @Test
    void computeZipEntry_returnsZipEntryWithNameFromStaticHelper() {
        // GIVEN
        String inputFileName = "mylogfile.log.gz";
        String expectedEntryName = "mylogfile.log";
        // Stub the static helper to return the expected entry name when called
        // with the supplied filename and the mocked CompressionMode.
        compressorStaticMock.when(() -> Compressor.computeFileNameStrWithoutCompSuffix(eq(inputFileName), same(compressionMode))).thenReturn(expectedEntryName);
        // WHEN
        ZipEntry result = compressor.computeZipEntry(inputFileName);
        // THEN
        assertNotNull(result, "computeZipEntry should never return null");
        assertEquals(expectedEntryName, result.getName(), "The ZipEntry name must be the value returned by the static helper");
    }

    @ParameterizedTest(name = "[{index}] filename=''{0}'' → expected entry=''{1}''")
    @CsvSource({ // filename,                expectedEntryName
    "'logfile.log.gz',        'logfile.log'", "'logfile.log',           'logfile.log'" })
    void computeZipEntry_suffixHandling_GzipMode(String filename, String expectedEntryName) {
        // Stub the static helper to return the expected name for each input.
        compressorStaticMock.when(() -> Compressor.computeFileNameStrWithoutCompSuffix(eq(filename), same(compressionMode))).thenReturn(expectedEntryName);
        // Act
        ZipEntry entry = compressor.computeZipEntry(filename);
        // Assert
        assertNotNull(entry, "ZipEntry must not be null");
        assertEquals(expectedEntryName, entry.getName(), "ZipEntry name should match the transformed filename");
    }

    @Test
    void computeZipEntry_nullFilename_throwsNullPointerException() {
        // Stub the static helper to throw NPE when filename is null.
        compressorStaticMock.when(() -> Compressor.computeFileNameStrWithoutCompSuffix(isNull(), same(compressionMode))).thenThrow(NullPointerException.class);
        // Act & Assert – cast null to String to disambiguate the overloaded method.
        assertThrows(NullPointerException.class, () -> compressor.computeZipEntry((String) null), "Passing null as filename should result in NullPointerException");
    }

    @Test
    void computeZipEntry_nullCompressionMode_throwsNullPointerException() {
        // Create a Compressor with a null CompressionMode.
        Compressor compressorWithNullMode = new Compressor(null);
        // Stub the static helper to throw NPE when compressionMode argument is null.
        compressorStaticMock.when(() -> Compressor.computeFileNameStrWithoutCompSuffix(eq("logfile.log.gz"), isNull())).thenThrow(NullPointerException.class);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> compressorWithNullMode.computeZipEntry("logfile.log.gz"), "A null CompressionMode should cause NullPointerException");
    }

    @Test
    void computeZipEntry_emptyResultingName_throwsIllegalArgumentException() {
        String filename = ".gz";
        // Stub the static helper to return an empty string.
        compressorStaticMock.when(() -> Compressor.computeFileNameStrWithoutCompSuffix(eq(filename), same(compressionMode))).thenReturn("");
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> compressor.computeZipEntry(filename), "An empty ZipEntry name must cause IllegalArgumentException");
    }

    @Test
    void computeZipEntry_invalidPattern_throwsIllegalArgumentExceptionFromHelper() {
        String filename = "logfile..log.gz";
        // Stub the static helper to throw IllegalArgumentException.
        compressorStaticMock.when(() -> Compressor.computeFileNameStrWithoutCompSuffix(eq(filename), same(compressionMode))).thenThrow(IllegalArgumentException.class);
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> compressor.computeZipEntry(filename), "Invalid filename pattern should propagate IllegalArgumentException");
    }
}
