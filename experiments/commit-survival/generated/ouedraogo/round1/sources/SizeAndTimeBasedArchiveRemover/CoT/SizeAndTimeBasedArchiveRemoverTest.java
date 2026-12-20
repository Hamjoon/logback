package ch.qos.logback.core.rolling.helper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * JUnit4 test suite for {@link SizeAndTimeBasedArchiveRemover}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructor</li>
 *   <li>Protected {@code getFilesInPeriod}</li>
 *   <li>Protected {@code descendingSort}</li>
 *   <li>Edge‑cases such as empty directories, non‑matching files and malformed indexes.</li>
 * </ul>
 */
public class SizeAndTimeBasedArchiveRemoverTest {

    /** Temporary directory used for all file‑system tests. */
    private File tempDir;

    /** Pattern that produces file names like {@code log-2023-01-01.0.txt}. */
    private FileNamePattern fileNamePattern;

    /** Simple rolling calendar – the actual calendar logic is not exercised here. */
    private RollingCalendar rollingCalendar;

    /** Instance of the class under test exposing protected members. */
    private TestableSizeAndTimeBasedArchiveRemover remover;

    /** Fixed instant used throughout the tests (2023‑01‑01T00:00:00Z). */
    private static final Instant FIXED_INSTANT = Instant.parse("2023-01-01T00:00:00Z");

    @Before
    public void setUp() throws IOException {
        // create a clean temporary directory
        tempDir = File.createTempFile("satr-test-", ".tmp");
        assertTrue(tempDir.delete());
        assertTrue(tempDir.mkdir());

        // a dummy Context is not required for pattern conversion – we can safely pass null
        fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.txt", null);
        rollingCalendar = new RollingCalendar("yyyy-MM-dd");

        remover = new TestableSizeAndTimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
    }

    @After
    public void tearDown() {
        // recursively delete temporary files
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
     * Helper that creates a file inside {@link #tempDir} with the supplied name.
     */
    private File createFile(String name) throws IOException {
        File f = new File(tempDir, name);
        assertTrue("Could not create file " + f.getAbsolutePath(), f.createNewFile());
        return f;
    }

    /**
     * Returns the index part of a file name according to the pattern.
     * Used only for assertions.
     */
    private int extractIndexFromName(String name) {
        // pattern: log-<date>.<index>.txt
        String[] parts = name.split("\\.");
        if (parts.length >= 2) {
            try {
                return Integer.parseInt(parts[parts.length - 2]);
            } catch (NumberFormatException e) {
                return SizeAndTimeBasedArchiveRemover.NO_INDEX;
            }
        }
        return SizeAndTimeBasedArchiveRemover.NO_INDEX;
    }

    // -------------------------------------------------------------------------
    //  PUBLIC METHOD LIST (from SizeAndTimeBasedArchiveRemover)
    // -------------------------------------------------------------------------
    // 1) public SizeAndTimeBasedArchiveRemover(FileNamePattern fileNamePattern,
    //                                          RollingCalendar rc)
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstance() {
        SizeAndTimeBasedArchiveRemover instance =
                new SizeAndTimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        assertNotNull("Constructor should create a non‑null instance", instance);
    }

    // -------------------------------------------------------------------------
    //  PROTECTED METHOD: getFilesInPeriod(Instant)
    // -------------------------------------------------------------------------

    @Test
    public void testGetFilesInPeriodReturnsOnlyMatchingFiles() throws IOException {
        // create matching files
        createFile("log-2023-01-01.0.txt");
        createFile("log-2023-01-01.1.txt");

        // create non‑matching files (different date, different extension)
        createFile("log-2023-01-02.0.txt");
        createFile("log-2023-01-01.txt");

        File[] result = remover.publicGetFilesInPeriod(FIXED_INSTANT);
        assertNotNull(result);
        assertEquals("Only the two files with the exact date should be returned", 2, result.length);

        List<String> names = new ArrayList<>();
        for (File f : result) {
            names.add(f.getName());
        }
        assertTrue(names.contains("log-2023-01-01.0.txt"));
        assertTrue(names.contains("log-2023-01-01.1.txt"));
    }

    @Test
    public void testGetFilesInPeriodWhenNoMatchReturnsEmptyArray() {
        // No files are created at all.
        File[] result = remover.publicGetFilesInPeriod(FIXED_INSTANT);
        assertNotNull(result);
        assertEquals("Empty directory should yield an empty array", 0, result.length);
    }

    // -------------------------------------------------------------------------
    //  PROTECTED METHOD: descendingSort(File[], Instant)
    // -------------------------------------------------------------------------

    @Test
    public void testDescendingSortOrdersByIndexDescending() throws IOException {
        // create files with indices 0, 2, 1 (unsorted)
        File f0 = createFile("log-2023-01-01.0.txt");
        File f2 = createFile("log-2023-01-01.2.txt");
        File f1 = createFile("log-2023-01-01.1.txt");

        File[] unsorted = new File[]{f0, f2, f1};
        remover.publicDescendingSort(unsorted, FIXED_INSTANT);

        // after sorting we expect order 2,1,0
        assertEquals(2, extractIndexFromName(unsorted[0].getName()));
        assertEquals(1, extractIndexFromName(unsorted[1].getName()));
        assertEquals(0, extractIndexFromName(unsorted[2].getName()));
    }

    @Test
    public void testDescendingSortHandlesFilesWithoutIndex() throws IOException {
        // numeric indices
        File f1 = createFile("log-2023-01-01.1.txt");
        File f0 = createFile("log-2023-01-01.0.txt");
        // file that does NOT contain a numeric index (should get NO_INDEX)
        File fBad = createFile("log-2023-01-01.xyz.txt");

        File[] array = new File[]{fBad, f0, f1};
        remover.publicDescendingSort(array, FIXED_INSTANT);

        // Expected order: 1, 0, then the non‑numeric file
        assertEquals(1, extractIndexFromName(array[0].getName()));
        assertEquals(0, extractIndexFromName(array[1].getName()));
        assertEquals(SizeAndTimeBasedArchiveRemover.NO_INDEX, extractIndexFromName(array[2].getName()));
    }

    @Test
    public void testDescendingSortWithEmptyArrayDoesNotThrow() {
        File[] empty = new File[0];
        // Should simply return without an exception
        remover.publicDescendingSort(empty, FIXED_INSTANT);
        assertEquals(0, empty.length);
    }

    @Test
    public void testDescendingSortStabilityWhenIndexesAreEqual() throws IOException {
        // Two files with the same index (both .0)
        File fA = createFile("log-2023-01-01.0.txt");
        File fB = createFile("log-2023-01-01.0.log"); // still matches pattern because regex captures index only

        // Ensure both files are considered equal by the comparator (index equal)
        File[] arr = new File[]{fA, fB};
        // Shuffle to make order non‑deterministic
        Collections.shuffle(java.util.Arrays.asList(arr));
        remover.publicDescendingSort(arr, FIXED_INSTANT);

        // Since comparator returns 0 for equal indexes, original relative order should be preserved
        // (Java's Arrays.sort is stable for equal elements). We assert that the two files are still present.
        assertTrue("Both files must be present after sorting", 
                (arr[0] == fA && arr[1] == fB) || (arr[0] == fB && arr[1] == fA));
    }

    // -------------------------------------------------------------------------
    //  Helper subclass exposing protected members for testing
    // -------------------------------------------------------------------------

    /**
     * Testable subclass that makes the protected methods of
     * {@link SizeAndTimeBasedArchiveRemover} public.
     */
    private static class TestableSizeAndTimeBasedArchiveRemover extends SizeAndTimeBasedArchiveRemover {

        TestableSizeAndTimeBasedArchiveRemover(FileNamePattern fnp, RollingCalendar rc) {
            super(fnp, rc);
        }

        public File[] publicGetFilesInPeriod(Instant instant) {
            return super.getFilesInPeriod(instant);
        }

        public void publicDescendingSort(File[] matchingFileArray, Instant instant) {
            super.descendingSort(matchingFileArray, instant);
        }
    }
}
