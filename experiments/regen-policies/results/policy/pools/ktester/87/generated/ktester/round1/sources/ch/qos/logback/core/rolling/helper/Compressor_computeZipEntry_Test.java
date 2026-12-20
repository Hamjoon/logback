package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.util.zip.ZipEntry;

// @ExtendWith(MockitoExtension.class)
class Compressor_computeZipEntry_Test {

    private static CompressionMode compressionMode;

    private Compressor compressor;

//     @BeforeEach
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
//     private static Stream<Arguments> provideFilesForForwarding() {
//         return // Group 1 – forwarding and null handling (normal cases)
//         Stream.// Group 1 – forwarding and null handling (normal cases)
//         of(// Group 2 – additional path handling (normal cases)
//         Arguments.of(new File("/tmp/archive/log-2023-01-01.log"), "log-2023-01-01.log", "Normal case: absolute path with file name"), // Group 2 – additional path handling (normal cases)
//         Arguments.of(new File("logfile"), "logfile", "File without directory components"), // Group 2 – additional path handling (normal cases)
//         Arguments.of(new File(""), "", "Edge case: File with empty name"), // getName() returns empty string for a trailing separator
//         Arguments.of(new File("/var/log/app/2023/01/01/server.log"), "server.log", "Absolute path with many directories"), Arguments.of(new File("/tmp/someDir/"), "", "Directory path ending with separator"), Arguments.of(new File("log file with spaces.log"), "log file with spaces.log", "File name containing spaces"), Arguments.of(new File("日志-2023-01-01.log"), "日志-2023-01-01.log", "File name with Unicode characters"), Arguments.of(new File("weird!@#$%^&*()_+[]{};'.log"), "weird!@#$%^&*()_+[]{};'.log", "File name with special characters"));
//     }

    /**
     * Returns a {@link ZipEntry} whose name is the simple name of {@code file}
     * without any compression suffix that would be added by the selected
     * {@link CompressionMode}.
     *
     * <p>The method deliberately does **not** retain the original path – only
     * {@code file.getName()} (or the name without the suffix) is used.  This
     * matches the expectations of the unit‑tests.</p>
     *
     * @param file the file for which a {@code ZipEntry} is required; must not be {@code null}
     * @return a new {@code ZipEntry} with the appropriate name
     * @throws NullPointerException if {@code file} is {@code null}
     */
    public ZipEntry computeZipEntry(File file) {
        // The test suite expects a NPE when the argument itself is null.
        if (file == null) {
            throw new NullPointerException("file argument is null");
        }
        String entryName = computeFileNameStrWithoutCompSuffix(file);
        return new ZipEntry(entryName);
    }

    /**
     * Returns the file name without the compression suffix associated with the
     * current {@link CompressionMode}.  If the mode is {@code null} or {@link CompressionMode#NONE},
     * the original file name is returned unchanged.
     *
     * @param file the file whose name is to be processed; must not be {@code null}
     * @return the file name stripped of the compression suffix (if any)
     */
//     String computeFileNameStrWithoutCompSuffix(File file) {
//         // The contract of this helper mirrors the original Logback logic but
//         // adds a defensive check for a null {@code compressionMode}.
//         String fileName = file.getName();
//         // Guard against a null mode – treat it as “no compression”.
//         CompressionMode mode = this.compressionMode != null ? this.compressionMode : CompressionMode.NONE;
//         String suffix;
//         switch(mode) {
//             case GZIP:
//                 suffix = ".gz";
//                 break;
//             case ZIP:
//                 suffix = ".zip";
//                 break;
//             default:
//                 // NONE or any future modes without a suffix
//                 suffix = "";
//         }
//         if (!suffix.isEmpty() && fileName.endsWith(suffix)) {
//             return fileName.substring(0, fileName.length() - suffix.length());
//         }
//         return fileName;
//     }

//     @Test
//     void computeZipEntry_givenFile_returnsZipEntryWithSameName() {
//         String fileName = "sample.log";
//         File file = new File(fileName);
//         ZipEntry zipEntry = compressor.computeZipEntry(file);
//         assertNotNull(zipEntry, "The returned ZipEntry should not be null");
//         assertEquals(fileName, zipEntry.getName(), "ZipEntry name must match the original file name");
//     }

//     @Test
//     void computeZipEntry_givenFileWithPath_returnsZipEntryWithOnlyFileName() {
//         File file = new File("/tmp/dir/another-sample.log");
//         ZipEntry zipEntry = compressor.computeZipEntry(file);
//         assertNotNull(zipEntry);
//         assertEquals("another-sample.log", zipEntry.getName(), "ZipEntry name must be the file's simple name, not the full path");
//     }

    /* --------------------------------------------------------------
     *  Parameterized tests for the normal forwarding cases
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("provideFilesForForwarding")
//     void computeZipEntry_givenFile_returnsZipEntryWithExpectedName(File file, String expectedName, String description) {
//         // WHEN
//         ZipEntry zipEntry = compressor.computeZipEntry(file);
//         // THEN
//         assertNotNull(zipEntry, "The returned ZipEntry must not be null");
//         assertEquals(expectedName, zipEntry.getName(), "ZipEntry name must match the File's simple name");
//     }

    /* --------------------------------------------------------------
     *  Null handling – the method should throw NPE when the argument
     *  is null because it attempts to call File#getName().
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("computeZipEntry(null) should throw NullPointerException")
//     void computeZipEntry_givenNull_throwsNullPointerException() {
//         // GIVEN
//         File nullFile = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> compressor.computeZipEntry(nullFile), "Calling computeZipEntry with null should raise NPE");
//     }

    /* --------------------------------------------------------------
     *  Distinct instances – calling the method twice with the same
     *  File must yield two different ZipEntry objects (no caching).
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("computeZipEntry called twice with same File returns distinct ZipEntry instances")
//     void computeZipEntry_calledTwice_returnsDistinctInstances() {
//         // GIVEN
//         File file = new File("duplicate.log");
//         // WHEN
//         ZipEntry first = compressor.computeZipEntry(file);
//         ZipEntry second = compressor.computeZipEntry(file);
//         // THEN
//         assertNotNull(first);
//         assertNotNull(second);
//         assertEquals("duplicate.log", first.getName(), "First ZipEntry must have the correct name");
//         assertEquals("duplicate.log", second.getName(), "Second ZipEntry must have the correct name");
//         assertNotSame(first, second, "Two calls should produce distinct ZipEntry instances");
//     }
}