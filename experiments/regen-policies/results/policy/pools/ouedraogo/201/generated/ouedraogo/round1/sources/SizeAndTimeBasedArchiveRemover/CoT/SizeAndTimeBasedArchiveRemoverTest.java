package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.util.Arrays;
import java.util.Comparator;

import static org.junit.Assert.*;

public class SizeAndTimeBasedArchiveRemoverTest {

    /** --------------------------------------------------------------------
     *  Public API of {@link SizeAndTimeBasedArchiveRemover}
     *  --------------------------------------------------------------------
     *  1) public SizeAndTimeBasedArchiveRemover(FileNamePattern fileNamePattern,
     *                                            RollingCalendar rc)
     *
     *  The class inherits the public methods of {@link TimeBasedArchiveRemover}
     *  (clean, cleanAsynchronously, cleanPeriod, setMaxHistory, setTotalSizeCap,
     *  toString, etc.).  For the purpose of this test‑suite we focus on the
     *  behaviour that is specific to {@code SizeAndTimeBasedArchiveRemover}:
     *
     *  • protected File[] getFilesInPeriod(Instant instantOfPeriodToClean)
     *  • protected void descendingSort(File[] matchingFileArray, Instant instant)
     *
     *  Both methods are exercised through a small concrete subclass that
     *  exposes them as public methods.
     * -------------------------------------------------------------------- */

    /** --------------------------------------------------------------------
     *  Helper subclass that makes the protected methods visible for testing.
     * -------------------------------------------------------------------- */
    private static class TestableSizeAndTimeBasedArchiveRemover
            extends SizeAndTimeBasedArchiveRemover {

        TestableSizeAndTimeBasedArchiveRemover(FileNamePattern pattern,
                                               RollingCalendar rc) {
            super(pattern, rc);
        }

        /** expose the protected getFilesInPeriod */
        public File[] getFilesInPeriodPublic(Instant instant) {
            return super.getFilesInPeriod(instant);
        }

        /** expose the protected descendingSort */
        public void descendingSortPublic(File[] files, Instant instant) {
            super.descendingSort(files, instant);
        }
    }

    private File tempDir;
    private FileNamePattern fileNamePattern;
    private RollingCalendar rollingCalendar;
    private TestableSizeAndTimeBasedArchiveRemover remover;
    private final Instant testInstant = Instant.parse("2023-01-01T00:00:00Z");

    @Before
    public void setUp() throws IOException {
        // create a temporary directory that will act as the archive folder
        tempDir = Files.createTempDirectory("archiveTest").toFile();

        // pattern: log-%d{yyyy-MM-dd}.%i.txt  -> index captured as group 1
        String patternStr = "log-%d{yyyy-MM-dd}.%i.txt";
        fileNamePattern = new FileNamePattern(patternStr, (Context) null);
        rollingCalendar = new RollingCalendar("yyyy-MM-dd");

        remover = new TestableSizeAndTimeBasedArchiveRemover(fileNamePattern,
                                                             rollingCalendar);
    }

    @After
    public void tearDown() {
        // delete temporary files recursively
        deleteRecursively(tempDir);
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /** --------------------------------------------------------------------
     *  1. Basic test for the constructor – it should not throw and should keep
     *     the supplied arguments.
     * -------------------------------------------------------------------- */
    @Test
    public void testConstructor() {
        assertNotNull("remover instance must be created", remover);
    }

    /** --------------------------------------------------------------------
     *  2. getFilesInPeriod – happy path.
     *
     *  Create three files that match the pattern for the chosen instant.
     *  Verify that the returned array contains exactly those files (order
     *  is not guaranteed by the method itself).
     * -------------------------------------------------------------------- */
    @Test
    public void testGetFilesInPeriod_HappyPath() throws IOException {
        // create files: log-2023-01-01.0.txt , log-2023-01-01.1.txt , log-2023-01-01.2.txt
        for (int i = 0; i < 3; i++) {
            String fileName = String.format("log-2023-01-01.%d.txt", i);
            new File(tempDir, fileName).createNewFile();
        }

        // also create a non‑matching file to ensure it is ignored
        new File(tempDir, "unrelated.log").createNewFile();

        // invoke the method
        File[] result = remover.getFilesInPeriodPublic(testInstant);

        // verify
        assertNotNull(result);
        assertEquals("exactly three matching files should be returned", 3, result.length);
        // ensure each expected file is present
        for (int i = 0; i < 3; i++) {
            File expected = new File(tempDir,
                    String.format("log-2023-01-01.%d.txt", i));
            assertTrue("expected file should be in the result: " + expected.getName(),
                    Arrays.asList(result).contains(expected));
        }
    }

    /** --------------------------------------------------------------------
     *  3. getFilesInPeriod – edge case: no files for the period.
     * -------------------------------------------------------------------- */
    @Test
    public void testGetFilesInPeriod_NoFiles() {
        // no files are created in the temp directory
        File[] result = remover.getFilesInPeriodPublic(testInstant);
        assertNotNull("method should never return null", result);
        assertEquals("empty array expected when no files match", 0, result.length);
    }

    /** --------------------------------------------------------------------
     *  4. descendingSort – normal case with distinct indexes.
     *
     *  Files are deliberately shuffled before sorting; after invoking the
     *  method they must appear in descending index order (2,1,0).
     * -------------------------------------------------------------------- */
    @Test
    public void testDescendingSort_NormalCase() throws IOException {
        // create files with indexes 0, 1, 2
        File f0 = new File(tempDir, "log-2023-01-01.0.txt");
        File f1 = new File(tempDir, "log-2023-01-01.1.txt");
        File f2 = new File(tempDir, "log-2023-01-01.2.txt");
        f0.createNewFile();
        f1.createNewFile();
        f2.createNewFile();

        // shuffle the array
        File[] array = new File[] { f0, f2, f1 };
        remover.descendingSortPublic(array, testInstant);

        // expected order: f2, f1, f0
        assertArrayEquals("files should be sorted descending by index",
                new File[] { f2, f1, f0 }, array);
    }

    /** --------------------------------------------------------------------
     *  5. descendingSort – files without an index (NO_INDEX) should be placed
     *     after indexed files.
     * -------------------------------------------------------------------- */
    @Test
    public void testDescendingSort_WithNoIndexFiles() throws IOException {
        // indexed files
        File f0 = new File(tempDir, "log-2023-01-01.0.txt");
        File f1 = new File(tempDir, "log-2023-01-01.1.txt");
        f0.createNewFile();
        f1.createNewFile();

        // file that does NOT contain the %i token (no index)
        File noIndex = new File(tempDir, "log-2023-01-01.txt");
        noIndex.createNewFile();

        File[] array = new File[] { noIndex, f0, f1 };
        remover.descendingSortPublic(array, testInstant);

        // Expected order: f1, f0, noIndex
        assertArrayEquals("indexed files first, then files without index",
                new File[] { f1, f0, noIndex }, array);
    }

    /** --------------------------------------------------------------------
     *  6. descendingSort – duplicate index values (should be considered equal).
     * -------------------------------------------------------------------- */
    @Test
    public void testDescendingSort_DuplicateIndexes() throws IOException {
        // two files with the same index (1) – order between them is unspecified
        File fA = new File(tempDir, "log-2023-01-01.1.txt");
        File fB = new File(tempDir, "log-2023-01-01.1.txt"); // same name, but we create a second file with a different suffix to avoid clash
        File fBReal = new File(tempDir, "log-2023-01-01.1.bak");
        fA.createNewFile();
        fBReal.createNewFile();

        // a file with a higher index (2)
        File f2 = new File(tempDir, "log-2023-01-01.2.txt");
        f2.createNewFile();

        File[] array = new File[] { fA, fBReal, f2 };
        remover.descendingSortPublic(array, testInstant);

        // f2 must be first; the two files with index 1 can appear in any order after it
        assertEquals("first file must be the one with highest index", f2, array[0]);
        assertTrue("second file must have index 1", array[1].getName().contains(".1"));
        assertTrue("third file must have index 1", array[2].getName().contains(".1"));
    }

    /** --------------------------------------------------------------------
     *  7. Edge case for descendingSort – empty array (should stay empty and not
     *     throw any exception).
     * -------------------------------------------------------------------- */
    @Test
    public void testDescendingSort_EmptyArray() {
        File[] empty = new File[0];
        // should not throw
        remover.descendingSortPublic(empty, testInstant);
        assertEquals("empty array must remain empty", 0, empty.length);
    }

    /** --------------------------------------------------------------------
     *  8. Integration test: combine getFilesInPeriod + descendingSort.
     *
     *  Create a mixture of indexed and non‑indexed files, retrieve them via
     *  getFilesInPeriod, then sort them.  Verify the final order reflects the
     *  descending‑index rule.
     * -------------------------------------------------------------------- */
    @Test
    public void testIntegration_GetFilesAndSort() throws IOException {
        // indexed files
        File f0 = new File(tempDir, "log-2023-01-01.0.txt");
        File f2 = new File(tempDir, "log-2023-01-01.2.txt");
        f0.createNewFile();
        f2.createNewFile();

        // non‑indexed file
        File noIdx = new File(tempDir, "log-2023-01-01.txt");
        noIdx.createNewFile();

        // get files (order unspecified)
        File[] files = remover.getFilesInPeriodPublic(testInstant);
        assertEquals("three matching files expected", 3, files.length);

        // sort them
        remover.descendingSortPublic(files, testInstant);

        // expected order: f2, f0, noIdx
        assertArrayEquals("sorted order must be descending index then no‑index",
                new File[] { f2, f0, noIdx }, files);
    }
}
