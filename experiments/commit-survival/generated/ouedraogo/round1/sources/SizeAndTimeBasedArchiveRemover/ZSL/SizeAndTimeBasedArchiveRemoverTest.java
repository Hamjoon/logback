package ch.qos.logback.core.rolling.helper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

import static org.junit.Assert.*;

public class SizeAndTimeBasedArchiveRemoverTest {

    private File tempDir;
    private FileNamePattern fileNamePattern;
    private RollingCalendar rollingCalendar;
    private TestableSizeAndTimeBasedArchiveRemover remover;

    /**
     * Helper subclass that exposes the protected methods we need to test.
     */
    private static class TestableSizeAndTimeBasedArchiveRemover extends SizeAndTimeBasedArchiveRemover {
        TestableSizeAndTimeBasedArchiveRemover(FileNamePattern fileNamePattern, RollingCalendar rc) {
            super(fileNamePattern, rc);
        }

        void invokeDescendingSort(File[] files, Instant instant) {
            descendingSort(files, instant);
        }

        File[] invokeGetFilesInPeriod(Instant instant) {
            return getFilesInPeriod(instant);
        }

        String invokeCreateStemRegex(Instant instant) throws Exception {
            Method m = SizeAndTimeBasedArchiveRemover.class.getDeclaredMethod("createStemRegex", Instant.class);
            m.setAccessible(true);
            return (String) m.invoke(this, instant);
        }
    }

    @Before
    public void setUp() throws IOException {
        // create a temporary directory that will act as the archive folder
        tempDir = Files.createTempDirectory("logback-test-").toFile();
        // pattern: log-<date>.<index>.gz
        fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.gz", null);
        // rolling calendar for daily periods
        rollingCalendar = new RollingCalendar("yyyy-MM-dd");
        remover = new TestableSizeAndTimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
    }

    @After
    public void tearDown() {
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
     * Verify that the private createStemRegex method returns the regex that
     * matches only the file name (no directory part) for a given instant.
     */
    @Test
    public void testCreateStemRegex() throws Exception {
        Instant instant = Instant.parse("2023-01-15T00:00:00Z");
        // Expected regex is the pattern's regex for that fixed date, after the last slash.
        String expectedFullRegex = fileNamePattern.toRegexForFixedDate(instant);
        // Remove any leading directory part (everything up to the last '/')
        String expectedStem = expectedFullRegex.substring(expectedFullRegex.lastIndexOf('/') + 1);
        String actualStem = remover.invokeCreateStemRegex(instant);
        assertEquals("Stem regex should match expected", expectedStem, actualStem);
    }

    /**
     * Ensure that getFilesInPeriod returns only the files that belong to the
     * requested period (i.e. match the stem regex).
     */
    @Test
    public void testGetFilesInPeriod() throws IOException {
        // Create files for two different dates
        createFile("log-2023-01-01.0.gz");
        createFile("log-2023-01-01.1.gz");
        createFile("log-2023-01-02.0.gz"); // different day – should not be returned

        Instant targetInstant = Instant.parse("2023-01-01T00:00:00Z");
        File[] files = remover.invokeGetFilesInPeriod(targetInstant);

        // We expect exactly the two files belonging to 2023-01-01
        assertNotNull(files);
        assertEquals(2, files.length);
        String[] names = Arrays.stream(files).map(File::getName).toArray(String[]::new);
        assertThat(Arrays.asList(names), Matchers.containsInAnyOrder("log-2023-01-01.0.gz", "log-2023-01-01.1.gz"));
    }

    /**
     * Verify that descendingSort orders files by the integer index captured
     * from the file name, highest index first. Files without an index are placed
     * after indexed files.
     */
    @Test
    public void testDescendingSortOrdersByIndex() throws IOException {
        // Files with various indexes
        File f10 = createFile("log-2023-03-10.10.gz");
        File f2  = createFile("log-2023-03-10.2.gz");
        File f1  = createFile("log-2023-03-10.1.gz");
        // File without an index (no %i token)
        File fNoIdx = createFile("log-2023-03-10.gz");

        File[] array = new File[] { f1, fNoIdx, f2, f10 };
        Instant instant = Instant.parse("2023-03-10T00:00:00Z");

        remover.invokeDescendingSort(array, instant);

        // Expected order: 10, 2, 1, no-index
        assertEquals("log-2023-03-10.10.gz", array[0].getName());
        assertEquals("log-2023-03-10.2.gz",  array[1].getName());
        assertEquals("log-2023-03-10.1.gz",  array[2].getName());
        assertEquals("log-2023-03-10.gz",    array[3].getName());
    }

    /**
     * Verify that files which do not contain an index are treated as NO_INDEX (-1)
     * and are considered older than any indexed file.
     */
    @Test
    public void testDescendingSortHandlesNoIndexFiles() throws IOException {
        File fNoIdx1 = createFile("log-2023-04-01.gz");
        File fNoIdx2 = createFile("log-2023-04-01.log"); // does not match pattern at all
        File f5 = createFile("log-2023-04-01.5.gz");

        File[] array = new File[] { fNoIdx2, fNoIdx1, f5 };
        Instant instant = Instant.parse("2023-04-01T00:00:00Z");

        remover.invokeDescendingSort(array, instant);

        // Indexed file should come first, the two no‑index files after it (order between them is unspecified)
        assertEquals("log-2023-04-01.5.gz", array[0].getName());
        assertTrue(array[1].getName().startsWith("log-2023-04-01"));
        assertTrue(array[2].getName().startsWith("log-2023-04-01"));
    }

    /**
     * Helper to create an empty file inside the temporary directory.
     */
    private File createFile(String name) throws IOException {
        File f = new File(tempDir, name);
        // Ensure parent directories exist (they already do, but keep it safe)
        f.getParentFile().mkdirs();
        assertTrue("Failed to create file " + name, f.createNewFile());
        return f;
    }
}
