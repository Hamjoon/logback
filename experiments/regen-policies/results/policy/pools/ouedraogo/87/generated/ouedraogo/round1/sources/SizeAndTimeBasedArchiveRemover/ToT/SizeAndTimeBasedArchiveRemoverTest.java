package ch.qos.logback.core.rolling.helper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Arrays;
import static org.junit.Assert.*;

/**
 * Comprehensive tests for {@link SizeAndTimeBasedArchiveRemover}.
 *
 * The tests focus on the {@code descendingSort} behaviour because it
 * contains the only non‑trivial logic that can be exercised without
 * depending on the internal {@code FileFilterUtil} implementation.
 *
 * The test creates real temporary files on disk (no mocking of Logback
 * classes) and uses a concrete {@link FileNamePattern} and
 * {@link RollingCalendar} that are part of the public API.
 */
public class SizeAndTimeBasedArchiveRemoverTest {

    /** Temporary directory that holds the files created for the tests. */
    private File tempDir;

    /** Instance under test – a concrete subclass exposing the protected
     *  {@code descendingSort} method as public for the test suite. */
    private TestableSizeAndTimeBasedArchiveRemover remover;

    /** A fixed instant used for all tests (2023‑01‑01T00:00:00Z). */
    private static final Instant FIXED_INSTANT = ZonedDateTime.of(
            2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();

    /**
     * Helper subclass that makes the protected {@code descendingSort}
     * method public so the test can invoke it directly.
     */
    private static class TestableSizeAndTimeBasedArchiveRemover
            extends SizeAndTimeBasedArchiveRemover {

        TestableSizeAndTimeBasedArchiveRemover(FileNamePattern fnp,
                                               RollingCalendar rc) {
            super(fnp, rc);
        }

        /** expose protected method */
        @Override
        public void descendingSort(File[] matchingFileArray, Instant instant) {
            super.descendingSort(matchingFileArray, instant);
        }
    }

    @Before
    public void setUp() throws IOException {
        // create a dedicated temporary directory
        tempDir = File.createTempFile("satr_test_", "");
        assertTrue(tempDir.delete());               // we need a directory, not a file
        assertTrue(tempDir.mkdir());

        // pattern: log-<date>.<index>.log
        // The integer token (%i) is optional – Logback treats it as a capturing
        // group in the generated regular expression.
        FileNamePattern fileNamePattern =
                new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", null);
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

        remover = new TestableSizeAndTimeBasedArchiveRemover(fileNamePattern, rc);
    }

    @After
    public void tearDown() {
        // delete all files and the temporary folder
        if (tempDir != null && tempDir.isDirectory()) {
            for (File f : tempDir.listFiles()) {
                f.delete();
            }
            tempDir.delete();
        }
    }

    /**
     * Utility to create a file with the given name inside {@link #tempDir}
     * and ensure it exists on disk.
     */
    private File createFile(String name) throws IOException {
        File f = new File(tempDir, name);
        assertTrue("Unable to create file " + f.getAbsolutePath(), f.createNewFile());
        return f;
    }

    /**
     * Verify that {@code descendingSort} orders files by the integer index
     * captured by the pattern – highest index first (newest first).
     */
    @Test
    public void testDescendingSortOrdersByIndex() throws IOException {
        // files with indexes 0, 5, 2
        File f0 = createFile("log-2023-01-01.0.log");
        File f5 = createFile("log-2023-01-01.5.log");
        File f2 = createFile("log-2023-01-01.2.log");

        File[] array = new File[]{f0, f5, f2};
        remover.descendingSort(array, FIXED_INSTANT);

        // Expected order: 5, 2, 0
        assertArrayEquals(new File[]{f5, f2, f0}, array);
    }

    /**
     * Files that do not contain an index (i.e., the pattern does not match the
     * capturing group) should be treated as {@code NO_INDEX} (-1) and therefore
     * appear after any indexed files.
     */
    @Test
    public void testDescendingSortHandlesNoIndex() throws IOException {
        // indexed files
        File f3 = createFile("log-2023-01-01.3.log");
        File f1 = createFile("log-2023-01-01.1.log");
        // file without an index – matches the date part only
        File fNoIdx = createFile("log-2023-01-01.log");

        File[] array = new File[]{fNoIdx, f1, f3};
        remover.descendingSort(array, FIXED_INSTANT);

        // Expected order: 3, 1, no‑index
        assertArrayEquals(new File[]{f3, f1, fNoIdx}, array);
    }

    /**
     * When two files have the same index the comparator returns 0,
     * meaning their relative order is unchanged (stable sort). This test
     * ensures that the implementation does not arbitrarily reorder such
     * entries.
     */
    @Test
    public void testDescendingSortStabilityWhenEqualIndices() throws IOException {
        // two files with the same index 4; they differ only by a suffix
        File fA = createFile("log-2023-01-01.4.log");
        File fB = createFile("log-2023-01-01.4.log.bak"); // not matched by the regex -> NO_INDEX

        // Place them in reverse order to see if stability keeps original order
        File[] array = new File[]{fB, fA};
        remover.descendingSort(array, FIXED_INSTANT);

        // fA has index 4, fB has NO_INDEX, so fA must come first.
        assertArrayEquals(new File[]{fA, fB}, array);
    }

    /**
     * Ensure that the regular expression used for index extraction contains
     * exactly one capturing group. This indirectly validates the private
     * {@code createStemRegex} logic.
     */
    @Test
    public void testStemRegexContainsSingleCapturingGroup() throws Exception {
        // Use reflection to invoke the private method
        java.lang.reflect.Method m = SizeAndTimeBasedArchiveRemover.class
                .getDeclaredMethod("createStemRegex", Instant.class);
        m.setAccessible(true);
        String stemRegex = (String) m.invoke(remover, FIXED_INSTANT);

        // The regex should have exactly one pair of parentheses for the index.
        // Count '(' characters that are not escaped.
        int openParenCount = 0;
        for (int i = 0; i < stemRegex.length(); i++) {
            if (stemRegex.charAt(i) == '(' && (i == 0 || stemRegex.charAt(i - 1) != '\\')) {
                openParenCount++;
            }
        }
        assertEquals("Stem regex should contain a single capturing group for the index",
                1, openParenCount);
    }
}
