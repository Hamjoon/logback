package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class SizeAndTimeBasedArchiveRemoverTest {

    /** Minimal stub implementation of {@link Context}. */
    private static class DummyContext implements Context {
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addObject(Object o) {}
        @Override public Object getObject(String key) { return null; }
        @Override public Object putObject(String key, Object value) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return new java.util.HashMap<>(); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
    }

    private File tempDir;
    private SizeAndTimeBasedArchiveRemover remover;
    private FileNamePattern fileNamePattern;
    private RollingCalendar rollingCalendar;
    private final Instant testInstant = Instant.parse("2023-01-01T00:00:00Z");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            .withZone(ZoneOffset.UTC);

    @Before
    public void setUp() throws IOException {
        // Create a temporary directory that will act as the log archive folder
        tempDir = java.nio.file.Files.createTempDirectory("logback-test-").toFile();
        tempDir.deleteOnExit();

        // Pattern: logs/app-2023-01-01.<index>.log
        //   %d{yyyy-MM-dd} -> fixed date part
        //   %i            -> integer index
        //   .log          -> extension
        String pattern = tempDir.getAbsolutePath() + File.separator + "app-%d{yyyy-MM-dd}.%i.log";
        fileNamePattern = new FileNamePattern(pattern, new DummyContext());

        // RollingCalendar is required by the remover – we use the same date pattern
        rollingCalendar = new RollingCalendar("yyyy-MM-dd");

        remover = new SizeAndTimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
    }

    /** Helper to delete a directory tree. */
    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /**
     * Creates a set of files that match the pattern for the given instant.
     * Files are created for the supplied indices (e.g. 0,1,2).
     *
     * @param indices indices to embed in the file name
     * @return the set of {@link File} objects created
     */
    private Set<File> createMatchingFiles(int... indices) throws IOException {
        Set<File> created = new HashSet<>();
        for (int idx : indices) {
            // Use the same conversion logic the remover uses to build the file name
            String filePath = fileNamePattern.convertMultipleArguments(testInstant, idx);
            File f = new File(filePath);
            // Ensure parent directory exists
            File parent = f.getParentFile();
            if (!parent.exists()) {
                assertTrue("Failed to create parent dirs", parent.mkdirs());
            }
            // Actually create the empty file on disk
            assertTrue("Failed to create file " + f.getAbsolutePath(), f.createNewFile());
            f.deleteOnExit();
            created.add(f);
        }
        return created;
    }

    @Test
    public void testGetFilesInPeriodReturnsAllMatchingFiles() throws Exception {
        // Create three files that match the pattern for the test instant
        Set<File> expectedFiles = createMatchingFiles(0, 1, 2);

        // The method under test
        File[] result = remover.getFilesInPeriod(testInstant);

        assertNotNull("Result should not be null", result);
        assertEquals("Should find exactly three files", expectedFiles.size(), result.length);

        // Verify that each expected file appears in the result
        Set<String> resultNames = new HashSet<>();
        for (File f : result) {
            resultNames.add(f.getAbsolutePath());
        }
        for (File expected : expectedFiles) {
            assertTrue("Missing expected file: " + expected.getAbsolutePath(),
                    resultNames.contains(expected.getAbsolutePath()));
        }
    }

    @Test
    public void testDescendingSortOrdersByIndexDescending() throws Exception {
        // Create files with indices out of order
        Set<File> created = createMatchingFiles(0, 1, 2, 3);
        File[] unsorted = created.toArray(new File[0]);

        // Shuffle the array deliberately to make the order unpredictable
        java.util.Collections.shuffle(java.util.Arrays.asList(unsorted));

        // Invoke the protected descendingSort method via reflection
        Method sortMethod = SizeAndTimeBasedArchiveRemover.class
                .getDeclaredMethod("descendingSort", File[].class, Instant.class);
        sortMethod.setAccessible(true);
        sortMethod.invoke(remover, (Object) unsorted, testInstant);

        // After sorting, the order must be 3,2,1,0 (descending indices)
        int[] expectedOrder = {3, 2, 1, 0};
        for (int i = 0; i < expectedOrder.length; i++) {
            String expectedPath = fileNamePattern.convertMultipleArguments(testInstant, expectedOrder[i]);
            assertEquals("File at position " + i + " has unexpected name",
                    expectedPath, unsorted[i].getAbsolutePath());
        }
    }

    @Test
    public void testDescendingSortPlacesFilesWithoutIndexLast() throws Exception {
        // Create normal indexed files
        Set<File> indexed = createMatchingFiles(0, 1);
        // Create an extra file that does NOT contain an index (no %i part)
        String noIndexPath = tempDir.getAbsolutePath() + File.separator + "app-" +
                dateFormatter.format(testInstant) + ".log";
        File noIndexFile = new File(noIndexPath);
        assertTrue("Failed to create no‑index file", noIndexFile.createNewFile());
        noIndexFile.deleteOnExit();

        File[] mixed = new File[]{noIndexFile,
                new File(fileNamePattern.convertMultipleArguments(testInstant, 0)),
                new File(fileNamePattern.convertMultipleArguments(testInstant, 1))};

        // Invoke descendingSort
        Method sortMethod = SizeAndTimeBasedArchiveRemover.class
                .getDeclaredMethod("descendingSort", File[].class, Instant.class);
        sortMethod.setAccessible(true);
        sortMethod.invoke(remover, (Object) mixed, testInstant);

        // Expected order: index 1, index 0, then the no‑index file
        assertEquals("First file should be index 1",
                fileNamePattern.convertMultipleArguments(testInstant, 1), mixed[0].getAbsolutePath());
        assertEquals("Second file should be index 0",
                fileNamePattern.convertMultipleArguments(testInstant, 0), mixed[1].getAbsolutePath());
        assertEquals("Last file should be the one without an index",
                noIndexFile.getAbsolutePath(), mixed[2].getAbsolutePath());
    }

    @Test
    public void testGetFilesInPeriodWhenNoFilesMatchReturnsEmptyArray() throws Exception {
        // Ensure the directory is empty – we do not create any matching files
        File[] result = remover.getFilesInPeriod(testInstant);
        // The contract of FileFilterUtil is to return an empty array when nothing matches
        assertNotNull("Result should never be null", result);
        assertEquals("Should be zero files when none match", 0, result.length);
    }

    @Test
    public void testDescendingSortWithEmptyArrayDoesNotThrow() throws Exception {
        File[] empty = new File[0];
        Method sortMethod = SizeAndTimeBasedArchiveRemover.class
                .getDeclaredMethod("descendingSort", File[].class, Instant.class);
        sortMethod.setAccessible(true);
        // Should simply return without exception
        sortMethod.invoke(remover, (Object) empty, testInstant);
        assertEquals("Empty array should remain empty", 0, empty.length);
    }
}
