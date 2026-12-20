package ch.qos.logback.core.rolling.helper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Arrays;

import static org.junit.Assert.*;

public class SizeAndTimeBasedArchiveRemoverTest {

    private File tempDir;
    private FileNamePattern fileNamePattern;
    private RollingCalendar rollingCalendar;
    private SizeAndTimeBasedArchiveRemover remover;

    @Before
    public void setUp() throws IOException {
        // create a temporary directory that will hold the test files
        tempDir = Files.createTempDirectory("satr-test").toFile();

        // pattern: log-<date>.<index>.log   (index is optional integer token)
        // we pass a null Context because the class under test does not use it for the behaviours we exercise
        fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", null);
        rollingCalendar = new RollingCalendar("yyyy-MM-dd");
        remover = new SizeAndTimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
    }

    @After
    public void tearDown() {
        // delete all files and the temporary directory
        if (tempDir != null && tempDir.isDirectory()) {
            for (File f : tempDir.listFiles()) {
                f.delete();
            }
            tempDir.delete();
        }
    }

    /**
     * Helper to invoke the protected {@code getFilesInPeriod} method via reflection.
     */
    private File[] invokeGetFilesInPeriod(Instant instant) throws Exception {
        Method m = SizeAndTimeBasedArchiveRemover.class
                .getDeclaredMethod("getFilesInPeriod", Instant.class);
        m.setAccessible(true);
        return (File[]) m.invoke(remover, instant);
    }

    /**
     * Helper to invoke the protected {@code descendingSort} method via reflection.
     */
    private void invokeDescendingSort(File[] files, Instant instant) throws Exception {
        Method m = SizeAndTimeBasedArchiveRemover.class
                .getDeclaredMethod("descendingSort", File[].class, Instant.class);
        m.setAccessible(true);
        m.invoke(remover, files, instant);
    }

    /**
     * Creates a physical file with the given name inside the temporary directory.
     */
    private File createFile(String name) throws IOException {
        File f = new File(tempDir, name);
        assertTrue("Failed to create test file " + f.getAbsolutePath(), f.createNewFile());
        return f;
    }

    /**
     * Test that {@code getFilesInPeriod} returns only files that match the
     * generated stem‑regex for the supplied instant.
     */
    @Test
    public void testGetFilesInPeriod_FiltersCorrectly() throws Exception {
        // Instant representing 2023‑01‑01 UTC
        Instant instant = LocalDate.of(2023, 1, 1).atStartOfDay(ZoneOffset.UTC).toInstant();

        // Files that should match (same date, any index)
        String matchingName0 = fileNamePattern.convertMultipleArguments(instant, 0);
        String matchingName1 = fileNamePattern.convertMultipleArguments(instant, 1);
        File matching0 = createFile(matchingName0);
        File matching1 = createFile(matchingName1);

        // File with a different date – must NOT be returned
        Instant otherInstant = LocalDate.of(2023, 2, 1).atStartOfDay(ZoneOffset.UTC).toInstant();
        String nonMatchingName = fileNamePattern.convertMultipleArguments(otherInstant, 0);
        File nonMatching = createFile(nonMatchingName);

        // Invoke the protected method
        File[] result = invokeGetFilesInPeriod(instant);

        // Verify that only the two matching files are present (order is not important)
        assertEquals("Expected exactly two files for the period", 2, result.length);
        assertTrue("Result should contain " + matching0.getName(),
                Arrays.stream(result).anyMatch(f -> f.getName().equals(matching0.getName())));
        assertTrue("Result should contain " + matching1.getName(),
                Arrays.stream(result).anyMatch(f -> f.getName().equals(matching1.getName())));
        assertFalse("Result must not contain the non‑matching file",
                Arrays.stream(result).anyMatch(f -> f.getName().equals(nonMatching.getName())));
    }

    /**
     * Test that {@code descendingSort} orders files by the captured index in
     * descending order (newest first). Files without an index are placed after
     * indexed files.
     */
    @Test
    public void testDescendingSort_OrdersByIndex() throws Exception {
        // Use the same instant for all files – the date part of the name will be identical
        Instant instant = LocalDate.of(2023, 3, 15).atStartOfDay(ZoneOffset.UTC).toInstant();

        // Create files with various indexes
        File fIdx0 = createFile(fileNamePattern.convertMultipleArguments(instant, 0));
        File fIdx2 = createFile(fileNamePattern.convertMultipleArguments(instant, 2));
        File fIdx1 = createFile(fileNamePattern.convertMultipleArguments(instant, 1));

        // Create a file that lacks the integer token (simulated by removing the ".%i" part)
        String nameWithoutIdx = "log-" + LocalDate.of(2023, 3, 15) + ".log";
        File fNoIdx = createFile(nameWithoutIdx);

        // Put them in a deliberately unsorted array
        File[] unsorted = new File[]{fIdx0, fIdx2, fNoIdx, fIdx1};

        // Apply the descending sort
        invokeDescendingSort(unsorted, instant);

        // Expected order: index 2, 1, 0, then the file without an index
        int[] expectedIndexes = {2, 1, 0, SizeAndTimeBasedArchiveRemover.NO_INDEX};

        for (int i = 0; i < unsorted.length; i++) {
            String fileName = unsorted[i].getName();
            if (i < 3) { // the first three must contain an index
                int expected = expectedIndexes[i];
                // Extract the index from the file name (the part after the last dot, before ".log")
                String idxStr = fileName.substring(fileName.lastIndexOf('.') + 1, fileName.lastIndexOf(".log"));
                int actualIdx = Integer.parseInt(idxStr);
                assertEquals("File at position " + i + " should have index " + expected, expected, actualIdx);
            } else {
                // The last file should be the one without an index
                assertEquals("Last file should be the one without an index", fNoIdx.getName(), fileName);
            }
        }
    }

    /**
     * Edge case: when none of the files contain an index, the comparator should
     * leave the original order unchanged (because all indexes are {@code NO_INDEX}).
     */
    @Test
    public void testDescendingSort_AllNoIndex_StableOrder() throws Exception {
        Instant instant = LocalDate.of(2023, 4, 10).atStartOfDay(ZoneOffset.UTC).toInstant();

        // Files without an integer token
        File a = createFile("log-" + LocalDate.of(2023, 4, 10) + ".log");
        File b = createFile("log-" + LocalDate.of(2023, 4, 10) + ".log.1"); // still no %i token in pattern, treated as no index
        File c = createFile("log-" + LocalDate.of(2023, 4, 10) + ".txt");   // different extension, also no index

        File[] original = new File[]{a, b, c};

        // Clone the array to compare after sorting
        File[] afterSort = original.clone();

        invokeDescendingSort(afterSort, instant);

        // Order must be unchanged
        assertArrayEquals("When no index is present, order should stay the same", original, afterSort);
    }
}
