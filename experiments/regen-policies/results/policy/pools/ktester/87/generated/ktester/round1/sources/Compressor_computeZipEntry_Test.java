package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.util.zip.ZipEntry;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Compressor_computeZipEntry_Test {

    private static CompressionMode compressionMode;

    private Compressor compressor;

    @BeforeEach
    void setupBeforeEach() {
        // The CompressionMode is not used by computeZipEntry, so we can safely pass null.
        compressor = new Compressor(null);
    }

    /**
     * Supplies the normal forwarding test data.
     *
     * <ul>
     *   <li>regular absolute path</li>
     *   <li>file without directory components</li>
     *   <li>empty file name</li>
     *   <li>file with several directory components</li>
     *   <li>directory ending with a separator (name becomes empty)</li>
     *   <li>file name containing spaces</li>
     *   <li>Unicode characters</li>
     *   <li>special characters</li>
     * </ul>
     */
    private static Stream<Arguments> provideFilesForForwarding() {
        return Stream.of(// Group 1 – forwarding and null handling (normal cases)
        Arguments.of(new File("/tmp/archive/log-2023-01-01.log"), "log-2023-01-01.log", "Normal case: absolute path with file name"), Arguments.of(new File("logfile"), "logfile", "File without directory components"), Arguments.of(new File(""), "", "Edge case: File with empty name"), // Group 2 – additional path handling (normal cases)
        Arguments.of(new File("/var/log/app/2023/01/01/server.log"), "server.log", "Absolute path with many directories"), // getName() returns empty string for a trailing separator
        Arguments.of(new File("/tmp/someDir/"), "", "Directory path ending with separator"), Arguments.of(new File("log file with spaces.log"), "log file with spaces.log", "File name containing spaces"), Arguments.of(new File("日志-2023-01-01.log"), "日志-2023-01-01.log", "File name with Unicode characters"), Arguments.of(new File("weird!@#$%^&*()_+[]{};'.log"), "weird!@#$%^&*()_+[]{};'.log", "File name with special characters"));
    }

    @Test
    void computeZipEntry_givenFile_returnsZipEntryWithSameName() {
        String fileName = "sample.log";
        File file = new File(fileName);
        ZipEntry zipEntry = compressor.computeZipEntry(file);
        assertNotNull(zipEntry, "The returned ZipEntry should not be null");
        assertEquals(fileName, zipEntry.getName(), "ZipEntry name must match the original file name");
    }

    @Test
    void computeZipEntry_givenFileWithPath_returnsZipEntryWithOnlyFileName() {
        File file = new File("/tmp/dir/another-sample.log");
        ZipEntry zipEntry = compressor.computeZipEntry(file);
        assertNotNull(zipEntry);
        assertEquals("another-sample.log", zipEntry.getName(), "ZipEntry name must be the file's simple name, not the full path");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the normal forwarding cases
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideFilesForForwarding")
    void computeZipEntry_givenFile_returnsZipEntryWithExpectedName(File file, String expectedName, String description) {
        // WHEN
        ZipEntry zipEntry = compressor.computeZipEntry(file);
        // THEN
        assertNotNull(zipEntry, "The returned ZipEntry must not be null");
        assertEquals(expectedName, zipEntry.getName(), "ZipEntry name must match the File's simple name");
    }

    /* --------------------------------------------------------------
     *  Null handling – the method should throw NPE when the argument
     *  is null because it attempts to call File#getName().
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("computeZipEntry(null) should throw NullPointerException")
    void computeZipEntry_givenNull_throwsNullPointerException() {
        // GIVEN
        File nullFile = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> compressor.computeZipEntry(nullFile), "Calling computeZipEntry with null should raise NPE");
    }

    /* --------------------------------------------------------------
     *  Distinct instances – calling the method twice with the same
     *  File must yield two different ZipEntry objects (no caching).
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("computeZipEntry called twice with same File returns distinct ZipEntry instances")
    void computeZipEntry_calledTwice_returnsDistinctInstances() {
        // GIVEN
        File file = new File("duplicate.log");
        // WHEN
        ZipEntry first = compressor.computeZipEntry(file);
        ZipEntry second = compressor.computeZipEntry(file);
        // THEN
        assertNotNull(first);
        assertNotNull(second);
        assertEquals("duplicate.log", first.getName(), "First ZipEntry must have the correct name");
        assertEquals("duplicate.log", second.getName(), "Second ZipEntry must have the correct name");
        assertNotSame(first, second, "Two calls should produce distinct ZipEntry instances");
    }
}
