package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Comparator;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SizeAndTimeBasedArchiveRemover}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>Extraction of public API (constructor only, the rest is inherited).</li>
 *   <li>Basic behaviour of the overridden protected methods {@code getFilesInPeriod}
 *       and {@code descendingSort} (exposed via a test‑only subclass).</li>
 *   <li>Edge‑case handling such as empty directories, files without an index,
 *       {@code null} arguments and malformed patterns.</li>
 *   <li>Verification that the sorting is performed in descending order of the
 *       numeric index captured by the pattern.</li>
 * </ul>
 *
 * <p>No mocking framework is used – all objects are created through their
 * public constructors as required by the task description.
 */
public class SizeAndTimeBasedArchiveRemoverTest {

    /** Temporary folder that holds the generated log files for each test. */
    private File tempDir;

    /** Pattern that contains a date token (%d) and an integer token (%i). */
    private FileNamePattern fileNamePattern;

    /** Simple rolling calendar – the exact behaviour is irrelevant for the tests. */
    private RollingCalendar rollingCalendar;

    /** Instance of the class under test – a thin wrapper that makes the protected methods public. */
    private TestableSizeAndTimeBasedArchiveRemover remover;

    /**
     * Helper subclass that makes the {@code protected} methods of
     * {@link SizeAndTimeBasedArchiveRemover} publicly accessible for testing.
     */
    private static class TestableSizeAndTimeBasedArchiveRemover extends SizeAndTimeBasedArchiveRemover {

        TestableSizeAndTimeBasedArchiveRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

        /** Expose the protected method for the test suite. */
        @Override
        public File[] getFilesInPeriod(Instant instant) {
            return super.getFilesInPeriod(instant);
        }

        /** Expose the protected method for the test suite. */
        @Override
        public void descendingSort(File[] files, Instant instant) {
            super.descendingSort(files, instant);
        }
    }

    @Before
    public void setUp() throws IOException {
        // Create a temporary directory that will be automatically cleaned up.
        tempDir = Files.createTempDirectory("SizeAndTimeBasedArchiveRemoverTest").toFile();
        assertTrue("Temp directory should be writable", tempDir.canWrite());

        // Pattern: log-<date>-<index>.txt  (e.g. log-2023-01-01-0.txt)
        // The context can be null – Logback tolerates it for pattern handling.
        fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}-%i.txt", (Context) null);
        rollingCalendar = new RollingCalendar("yyyy-MM-dd");

        remover = new TestableSizeAndTimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
    }

    @After
    public void tearDown() {
        // Recursively delete the temporary folder.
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

    /**
     * Utility that creates a file with the given name inside the temporary directory.
     */
    private File createFile(String name) throws IOException {
        File f = new File(tempDir, name);
        assertTrue("Could not create file " + f.getAbsolutePath(), f.createNewFile());
        return f;
    }

    /**
     * Returns an {@link Instant} representing midnight UTC of the given date string
     * (format: yyyy-MM-dd).
     */
    private Instant instantOf(String yyyyMMdd) {
        ZonedDateTime zdt = ZonedDateTime.of(
                Integer.parseInt(yyyyMMdd.substring(0, 4)),
                Integer.parseInt(yyyyMMdd.substring(5, 7)),
                Integer.parseInt(yyyyMMdd.substring(8, 10)),
                0, 0, 0, 0, ZoneOffset.UTC);
        return zdt.toInstant();
    }

    /* ---------------------------------------------------------------------- */
    /*  1. PUBLIC API – constructor (the only public method declared here)    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructorCreatesInstance() {
        // The constructor is exercised in setUp(); just sanity‑check that the object exists.
        assertNotNull(remover);
    }

    /* ---------------------------------------------------------------------- */
    /*  2. BASIC FUNCTIONALITY OF getFilesInPeriod                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getFilesInPeriod_returnsAllMatchingFiles() throws IOException {
        // Create three files that match the pattern for 2023‑01‑01.
        createFile("log-2023-01-01-0.txt");
        createFile("log-2023-01-01-1.txt");
        createFile("log-2023-01-01-2.txt");

        // Also create a non‑matching file.
        createFile("log-2023-01-02-0.txt");

        Instant target = instantOf("2023-01-01");
        File[] result = remover.getFilesInPeriod(target);

        // Expect exactly the three files that belong to the requested day.
        assertEquals("Three matching files expected", 3, result.length);
        for (File f : result) {
            assertTrue("File name should start with expected stem",
                    f.getName().startsWith("log-2023-01-01-"));
        }
    }

    @Test
    public void getFilesInPeriod_returnsEmptyArrayWhenNoMatch() {
        // No files are created at all.
        Instant target = instantOf("2022-12-31");
        File[] result = remover.getFilesInPeriod(target);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test(expected = NullPointerException.class)
    public void getFilesInPeriod_throwsWhenInstantIsNull() {
        // The implementation forwards the instant to FileNamePattern, which does not accept null.
        remover.getFilesInPeriod(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  3. BASIC FUNCTIONALITY OF descendingSort                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void descendingSort_ordersByIndexDescending() throws IOException {
        // Create files with indices 0, 1, 2 (unsorted order on disk).
        createFile("log-2023-01-01-0.txt");
        createFile("log-2023-01-01-2.txt");
        createFile("log-2023-01-01-1.txt");

        File[] unsorted = tempDir.listFiles((dir, name) -> name.endsWith(".txt"));
        assertEquals(3, unsorted.length);

        // Shuffle them deliberately to make sure the sort is needed.
        // (The OS may already return them sorted; we reverse them to be safe.)
        java.util.Collections.reverse(java.util.Arrays.asList(unsorted));

        remover.descendingSort(unsorted, instantOf("2023-01-01"));

        // After sorting, the file with the highest index (2) should be first.
        assertEquals("log-2023-01-01-2.txt", unsorted[0].getName());
        assertEquals("log-2023-01-01-1.txt", unsorted[1].getName());
        assertEquals("log-2023-01-01-0.txt", unsorted[2].getName());
    }

    @Test
    public void descendingSort_leavesArrayUnchangedWhenAllIndicesEqual() throws IOException {
        // Files without an index (pattern does not capture anything) – they will all get NO_INDEX.
        createFile("log-2023-01-01-A.txt");
        createFile("log-2023-01-01-B.txt");

        File[] files = tempDir.listFiles((dir, name) -> name.endsWith(".txt"));
        assertEquals(2, files.length);

        // Capture original order.
        String firstBefore = files[0].getName();
        String secondBefore = files[1].getName();

        remover.descendingSort(files, instantOf("2023-01-01"));

        // Since both indexes are NO_INDEX, comparator returns 0 → order unchanged.
        assertEquals(firstBefore, files[0].getName());
        assertEquals(secondBefore, files[1].getName());
    }

    @Test
    public void descendingSort_handlesMixedIndexedAndNonIndexedFiles() throws IOException {
        // One proper indexed file and one file that does not contain an index.
        createFile("log-2023-01-01-5.txt"); // index 5
        createFile("log-2023-01-01-noindex.txt"); // no index → NO_INDEX

        File[] files = tempDir.listFiles((dir, name) -> name.endsWith(".txt"));
        assertEquals(2, files.length);

        remover.descendingSort(files, instantOf("2023-01-01"));

        // The indexed file (5) must appear before the non‑indexed one.
        assertEquals("log-2023-01-01-5.txt", files[0].getName());
        assertEquals("log-2023-01-01-noindex.txt", files[1].getName());
    }

    @Test(expected = NullPointerException.class)
    public void descendingSort_throwsWhenArrayIsNull() {
        remover.descendingSort(null, instantOf("2023-01-01"));
    }

    @Test(expected = NullPointerException.class)
    public void descendingSort_throwsWhenInstantIsNull() throws IOException {
        createFile("log-2023-01-01-0.txt");
        File[] files = tempDir.listFiles();
        remover.descendingSort(files, null);
    }

    /* ---------------------------------------------------------------------- */
    /*  4. Edge case – pattern that does not contain an integer token (%i)   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void descendingSort_withPatternMissingIntegerTokenTreatsAllAsNoIndex() throws IOException {
        // Re‑initialise the remover with a pattern that lacks %i.
        FileNamePattern patternWithoutIndex = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", (Context) null);
        remover = new TestableSizeAndTimeBasedArchiveRemover(patternWithoutIndex, rollingCalendar);

        // Create several files that only differ by date (no index part).
        createFile("log-2023-01-01.txt");
        createFile("log-2023-01-02.txt");

        File[] files = tempDir.listFiles((dir, name) -> name.endsWith(".txt"));
        assertEquals(2, files.length);

        // Sorting should not throw and should keep original order because every file gets NO_INDEX.
        String firstBefore = files[0].getName();
        String secondBefore = files[1].getName();

        remover.descendingSort(files, instantOf("2023-01-01"));
        assertEquals(firstBefore, files[0].getName());
        assertEquals(secondBefore, files[1].getName());
    }

    /* ---------------------------------------------------------------------- */
    /*  5. Verify toString() inheritance does not break (sanity check)        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toString_returnsNonNullString() {
        assertNotNull("toString() must not return null", remover.toString());
    }
}
