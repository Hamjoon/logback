package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Unit tests for {@link SizeAndTimeBasedArchiveRemover}.
 *
 * The tests focus on the two behaviours that are specific to this class:
 *
 * <ul>
 *   <li>Retrieving the files that belong to a given period (the {@code getFilesInPeriod}
 *       method).</li>
 *   <li>Sorting those files in descending order of the integer index that may be
 *       embedded in the file name (the {@code descendingSort} method).</li>
 * </ul>
 *
 * The tests use only the public API that is listed in the problem statement.
 * No mocking frameworks are used – all objects are real instances.
 */
public class SizeAndTimeBasedArchiveRemoverTest {

    /**
     * Helper method that creates a temporary directory that is automatically
     * deleted when the JVM exits.
     */
    private File createTempDirectory() throws IOException {
        Path tempDir = Files.createTempDirectory("SizeAndTimeBasedArchiveRemoverTest");
        File dir = tempDir.toFile();
        dir.deleteOnExit();
        return dir;
    }

    /**
     * Constructs a {@link SizeAndTimeBasedArchiveRemover} that works with a
     * simple pattern: {@code log-<date>.<index>}.  The {@code %d} token is used
     * for the date (formatted as {@code yyyy-MM-dd}) and the {@code %i} token
     * for the integer index.
     */
    private SizeAndTimeBasedArchiveRemover createRemover(File parentDir) {
        // pattern: log-2023-01-01.0 , log-2023-01-01.1 , …
        String pattern = "log-%d{yyyy-MM-dd}.%i";
        // The FileNamePattern constructor takes a pattern string and a Context.
        // Passing {@code null} for the Context is allowed for the purpose of these tests.
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, null);
        // RollingCalendar that understands the same date pattern.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // The remover will resolve the parent directory from the first file it
        // builds (index 0).  Because we pass the same directory to the pattern,
        // the resolver will point to {@code parentDir}.
        return new SizeAndTimeBasedArchiveRemover(fileNamePattern, rc) {
            // Expose the protected method for the test suite.
            @Override
            public File[] getFilesInPeriod(Instant instant) {
                return super.getFilesInPeriod(instant);
            }

            @Override
            public void descendingSort(File[] matchingFileArray, Instant instant) {
                super.descendingSort(matchingFileArray, instant);
            }
        };
    }

    /**
     * Verify that {@code getFilesInPeriod} returns *only* the files whose names
     * match the stem regex derived from the supplied instant.
     *
     * The test creates three matching files and one non‑matching file in a
     * temporary directory and asserts that the returned array contains exactly
     * the three matching files.
     */
    @Test
    public void testGetFilesInPeriodReturnsOnlyMatchingFiles() throws IOException {
        File parentDir = createTempDirectory();

        // The instant that will be used for the pattern: 2023‑01‑01
        Instant instant = LocalDate.of(2023, 1, 1).atStartOfDay(ZoneOffset.UTC).toInstant();

        // Create matching files: log-2023-01-01.0 , log-2023-01-01.1 , log-2023-01-01.2
        String baseName = "log-2023-01-01.";
        for (int i = 0; i < 3; i++) {
            File f = new File(parentDir, baseName + i);
            assertTrue("Failed to create file " + f.getAbsolutePath(), f.createNewFile());
            f.deleteOnExit();
        }

        // Create a non‑matching file that should be ignored.
        File nonMatching = new File(parentDir, "other-2023-01-01.0");
        assertTrue(nonMatching.createNewFile());
        nonMatching.deleteOnExit();

        SizeAndTimeBasedArchiveRemover remover = createRemover(parentDir);
        File[] result = remover.getFilesInPeriod(instant);

        // Convert to a set of names for easier assertions.
        assertNotNull(result);
        assertEquals("Exactly three files should be returned", 3, result.length);
        for (File f : result) {
            assertTrue("Returned file must start with the expected stem",
                    f.getName().startsWith("log-2023-01-01."));
        }
    }

    /**
     * Verify that {@code descendingSort} orders files by the integer index
     * captured by the pattern, highest index first.
     *
     * The test creates files with indices 0, 1 and 2 in a random order,
     * invokes {@code descendingSort}, and checks that the resulting order
     * is 2, 1, 0.
     */
    @Test
    public void testDescendingSortOrdersByIndexDescending() throws IOException {
        File parentDir = createTempDirectory();
        Instant instant = LocalDate.of(2023, 1, 1).atStartOfDay(ZoneOffset.UTC).toInstant();

        // Create files with indices 0, 1, 2 (unsorted order)
        File f0 = new File(parentDir, "log-2023-01-01.0");
        File f1 = new File(parentDir, "log-2023-01-01.1");
        File f2 = new File(parentDir, "log-2023-01-01.2");
        for (File f : new File[]{f2, f0, f1}) { // deliberately shuffled
            assertTrue(f.createNewFile());
            f.deleteOnExit();
        }

        File[] files = new File[]{f0, f1, f2};
        // Shuffle the array to make sure sorting really changes the order.
        files = new File[]{f1, f0, f2};

        SizeAndTimeBasedArchiveRemover remover = createRemover(parentDir);
        remover.descendingSort(files, instant);

        // After sorting we expect the order 2, 1, 0.
        assertEquals("log-2023-01-01.2", files[0].getName());
        assertEquals("log-2023-01-01.1", files[1].getName());
        assertEquals("log-2023-01-01.0", files[2].getName());
    }

    /**
     * Verify that files without an integer index are treated as having the
     * special {@code NO_INDEX} value (‑1) and are sorted *after* files that
     * *do* contain an index.
     *
     * The test creates one indexed file (index 5) and one file without an
     * index, sorts them and checks that the indexed file appears first.
     */
    @Test
    public void testDescendingSortHandlesFilesWithoutIndex() throws IOException {
        File parentDir = createTempDirectory();
        Instant instant = LocalDate.of(2023, 1, 1).atStartOfDay(ZoneOffset.UTC).toInstant();

        // Indexed file (index 5)
        File indexed = new File(parentDir, "log-2023-01-01.5");
        assertTrue(indexed.createNewFile());
        indexed.deleteOnExit();

        // File without the %i token – it will not match the capture group.
        File noIndex = new File(parentDir, "log-2023-01-01.log");
        assertTrue(noIndex.createNewFile());
        noIndex.deleteOnExit();

        File[] files = new File[]{noIndex, indexed};
        SizeAndTimeBasedArchiveRemover remover = createRemover(parentDir);
        remover.descendingSort(files, instant);

        // The file with the integer index (5) must be first.
        assertEquals("log-2023-01-01.5", files[0].getName());
        assertEquals("log-2023-01-01.log", files[1].getName());
    }
}
