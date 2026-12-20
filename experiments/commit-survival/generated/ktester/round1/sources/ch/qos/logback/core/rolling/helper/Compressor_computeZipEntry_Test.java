package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.util.zip.ZipEntry;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

class Compressor_computeZipEntry_Test {

    private Compressor compressor;

    @BeforeEach
    void setupBeforeEach() {
        // Use ZIP mode – the mode does not influence the simple name handling
        compressor = new Compressor(CompressionMode.ZIP);
    }

    /**
     * Provides a stream of arguments:
     * <ul>
     *   <li>File instance to pass to {@code computeZipEntry(File)}</li>
     *   <li>Expected name of the resulting {@link ZipEntry}</li>
     *   <li>Human‑readable description (used only for test readability)</li>
     * </ul>
     */
    private static Stream<Arguments> normalFileNameProvider() {
        return Stream.of(
                Arguments.of(new File("log.txt"), "log.txt",
                        "Standard file name – should be unchanged"),
                Arguments.of(new File("dir/subdir/log.txt"), "dir/subdir/log.txt",
                        "Path with directories – should preserve the relative path"),
                Arguments.of(new File("archive.log.gz"), "archive.log",
                        "File ending with .gz – suffix must be removed"),
                Arguments.of(new File("archive.log.zip"), "archive.log",
                        "File ending with .zip – suffix must be removed"),
                Arguments.of(new File(""), "",
                        "Empty file name – should result in an empty ZipEntry name")
        );
    }

    @Test
    void computeZipEntry_ShouldReturnEntryWithSameFileName() {
        // given
        File file = new File("sample.log");
        // when
        ZipEntry zipEntry = compressor.computeZipEntry(file);
        // then
        assertNotNull(zipEntry, "The returned ZipEntry must not be null");
        assertEquals("sample.log", zipEntry.getName(),
                "ZipEntry name must match the original file name");
    }

    @Test
    void computeZipEntry_WithDifferentFileName_ShouldPreserveName() {
        // given
        File file = new File("another-file.txt");
        // when
        ZipEntry zipEntry = compressor.computeZipEntry(file);
        // then
        assertNotNull(zipEntry);
        assertEquals("another-file.txt", zipEntry.getName(),
                "The ZipEntry name should be exactly the file's name");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalFileNameProvider")
    void computeZipEntry_ShouldReturnExpectedName(File file, String expectedName, String _description) {
        // when
        ZipEntry zipEntry = compressor.computeZipEntry(file);
        // then
        assertNotNull(zipEntry, "The returned ZipEntry must not be null");
        assertEquals(expectedName, zipEntry.getName(),
                "ZipEntry name does not match the expected value");
    }

    @Test
    void computeZipEntry_NullFile_ThrowsNullPointerException() {
        // Cast null to File to disambiguate the overloaded method call
        assertThrows(NullPointerException.class,
                () -> compressor.computeZipEntry((File) null),
                "Passing null should result in a NullPointerException");
    }

    @Test
    void computeZipEntry_FileWithNullName_ThrowsNullPointerException() {
        // Create a File subclass whose getName() returns null
        File fileWithNullName = new File("dummy") {
            @Override
            public String getName() {
                return null;
            }
        };
        assertThrows(NullPointerException.class,
                () -> compressor.computeZipEntry(fileWithNullName),
                "If File#getName() returns null, a NullPointerException is expected");
    }

    @Test
    void computeZipEntry_FileGetNameThrowsSecurityException_Propagates() {
        // Create a File subclass that throws SecurityException from getName()
        File securityExceptionFile = new File("dummy") {
            @Override
            public String getName() {
                throw new SecurityException("access denied");
            }
        };
        SecurityException thrown = assertThrows(SecurityException.class,
                () -> compressor.computeZipEntry(securityExceptionFile),
                "SecurityException from File#getName() must propagate");
        assertEquals("access denied", thrown.getMessage());
    }

    @Test
    void computeZipEntry_FileGetNameThrowsRuntimeException_Propagates() {
        // Create a File subclass that throws a generic RuntimeException from getName()
        File runtimeExceptionFile = new File("dummy") {
            @Override
            public String getName() {
                throw new RuntimeException("unexpected error");
            }
        };
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> compressor.computeZipEntry(runtimeExceptionFile),
                "RuntimeException from File#getName() must propagate");
        assertEquals("unexpected error", thrown.getMessage());
    }
}