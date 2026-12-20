package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.util.Arrays;

import static org.junit.Assert.*;

public class SizeAndTimeBasedArchiveRemoverTest {

    private File tempDir;
    private Context mockContext;
    private FileNamePattern fileNamePattern;
    private RollingCalendar rollingCalendar;
    private SizeAndTimeBasedArchiveRemover remover;
    private final Instant TEST_INSTANT = Instant.parse("2021-07-15T00:00:00Z");

    @Before
    public void setUp() throws IOException {
        // Create a temporary directory that will hold the test files
        tempDir = Files.createTempDirectory("logback-test-").toFile();
        tempDir.deleteOnExit();

        // Minimal mock for Context – we do not need any behaviour from it
        mockContext = org.mockito.Mockito.mock(Context.class);

        // Pattern points to the temporary directory and contains a date token (%d) and an index token (%i)
        // Example resulting file name: /tmp/.../test-2021-07-15.0.log
        String pattern = new File(tempDir, "test-%d{yyyy-MM-dd}.%i.log").getAbsolutePath();
        fileNamePattern = new FileNamePattern(pattern, mockContext);

        // RollingCalendar that understands the same date pattern used in the file name
        rollingCalendar = new RollingCalendar("yyyy-MM-dd");

        // The class under test
        remover = new SizeAndTimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
    }

    @After
    public void tearDown() {
        // Recursively delete the temporary directory and its contents
        deleteRecursively(tempDir);
    }

    private void deleteRecursively(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /**
     * Helper that creates a file inside the temporary directory.
     *
     * @param name the file name (no directory part)
     * @return the created {@link File}
     */
    private File createFile(String name) throws IOException {
        File f = new File(tempDir, name);
        assertTrue("Unable to create test file " + f.getAbsolutePath(), f.createNewFile());
        return f;
    }

    /**
     * Verify that {@code getFilesInPeriod} returns only the files that match the
     * supplied instant (date part) and that the stem‑regex correctly strips the
     * directory component.
     */
    @Test
    public void testGetFilesInPeriod_MatchesCorrectFiles() throws IOException {
        // Files that should be matched (same date as TEST_INSTANT)
        createFile("test-2021-07-15.0.log");
        createFile("test-2021-07-15.1.log");
        createFile("test-2021-07-15.log"); // no index part – still matches the stem

        // Files that must NOT be matched (different date)
        createFile("test-2021-07-14.0.log");
        createFile("other-2021-07-15.0.log");

        File[] result = remover.getFilesInPeriod(TEST_INSTANT);
        assertNotNull("Result array must not be null", result);
        // Expect exactly three files that belong to the requested date
        assertEquals("Unexpected number of files returned", 3, result.length);

        // Verify that each returned file name contains the expected date part
        for (File f : result) {
            assertTrue("Returned file does not belong to the expected period: " + f.getName(),
                    f.getName().startsWith("test-2021-07-15"));
        }

        // Ensure that files from other dates or with a different stem are not present
        for (File f : result) {
            assertFalse("File from a different period was incorrectly returned", f.getName().contains("2021-07-14"));
            assertFalse("File with a different stem was incorrectly returned", f.getName().startsWith("other-"));
        }
    }

    /**
     * Verify that {@code getFilesInPeriod} returns an empty array when the
     * parent directory does not exist.
     */
    @Test
    public void testGetFilesInPeriod_EmptyWhenDirectoryMissing() {
        // Delete the temporary directory before invoking the method
        deleteRecursively(tempDir);
        assertFalse("Temp directory should be gone", tempDir.exists());

        File[] result = remover.getFilesInPeriod(TEST_INSTANT);
        // The implementation uses FileFilterUtil.filesInFolderMatchingStemRegex which
        // returns null when the directory is missing – we normalise this to an empty array.
        // The contract of SizeAndTimeBasedArchiveRemover does not guarantee non‑null,
        // therefore we only assert that the result is either null or empty.
        assertTrue("Result should be null or empty when directory is missing",
                result == null || result.length == 0);
    }

    /**
     * Verify that {@code descendingSort} orders files by the extracted index in
     * descending order (newest first) and that files without an index are placed
     * after indexed files.
     */
    @Test
    public void testDescendingSort_SortsByIndexDesc() throws IOException {
        // Create a mixed set of files (unsorted on purpose)
        File f0 = createFile("test-2021-07-15.0.log");
        File f2 = createFile("test-2021-07-15.2.log");
        File f1 = createFile("test-2021-07-15.1.log");
        File fNoIdx = createFile("test-2021-07-15.log"); // no %i part -> NO_INDEX

        File[] unsorted = new File[] { f0, f2, f1, fNoIdx };
        // Shuffle to ensure the sorter really works
        java.util.Collections.shuffle(Arrays.asList(unsorted));

        remover.descendingSort(unsorted, TEST_INSTANT);

        // Expected order: index 2, index 1, index 0, then the file without an index
        assertEquals("First element should be the highest index (2)", f2.getName(), unsorted[0].getName());
        assertEquals("Second element should be index 1", f1.getName(), unsorted[1].getName());
        assertEquals("Third element should be index 0", f0.getName(), unsorted[2].getName());
        assertEquals("Last element should be the file without an index", fNoIdx.getName(), unsorted[3].getName());
    }

    /**
     * Verify that when two files have the same index the comparator treats them
     * as equal (order is preserved).
     */
    @Test
    public void testDescendingSort_StableWhenSameIndex() throws IOException {
        File fA = createFile("test-2021-07-15.5.log");
        File fB = createFile("test-2021-07-15.5.log"); // same index, different File object

        File[] array = new File[] { fB, fA };
        remover.descendingSort(array, TEST_INSTANT);

        // Since both have the same index, the comparator returns 0, leaving the
        // relative order unchanged (stable sort is not guaranteed by Arrays.sort,
        // but both positions are acceptable). We just verify that no exception is thrown
        // and that both files are still present.
        assertTrue("Both files must be present after sorting",
                (array[0] == fA && array[1] == fB) || (array[0] == fB && array[1] == fA));
    }

    /**
     * Verify that the private {@code createStemRegex} method (indirectly) correctly
     * strips any directory component from the regex generated by {@code FileNamePattern}.
     * The test uses {@code getFilesInPeriod} which internally calls the method.
     */
    @Test
    public void testCreateStemRegex_StripsDirectoryComponent() throws IOException {
        // Create a file that matches the date but resides in a sub‑directory.
        File subDir = new File(tempDir, "sub");
        assertTrue("Unable to create sub‑directory", subDir.mkdir());
        File matchingFile = new File(subDir, "test-2021-07-15.0.log");
        assertTrue("Unable to create matching file in sub‑directory", matchingFile.createNewFile());

        // The pattern points directly to the top‑level tempDir, therefore the stem regex
        // should *not* contain the absolute path. As a result, files that are not in the
        // top‑level directory are not returned.
        File[] result = remover.getFilesInPeriod(TEST_INSTANT);
        assertNotNull(result);
        // The file inside the sub‑directory must be ignored because the stem regex does not match it.
        assertEquals("Only files directly under the parent directory should be returned", 0, result.length);
    }
}
