package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

/**
 * Tests the protected {@code descendingSort(File[], Instant)} method of
 * {@link SizeAndTimeBasedArchiveRemover}. The method is expected to sort the
 * supplied file array in *descending* order (newest first). The test creates
 * three temporary files with distinct last‑modified timestamps and verifies
 * that after invoking the method the array is ordered from the most recent
 * file to the oldest.
 */
public class SizeAndTimeBasedArchiveRemover_descendingSort_2_STest {

    @Test
    public void testDescendingSort() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create a temporary directory to hold the test files
        Path tempDir = Files.createTempDirectory("satr-descending-sort-test");
        try {
            // Create three files with known timestamps
            File fileOld = createFileWithTimestamp(tempDir, "old.log", Instant.now().minusSeconds(300));
            File fileMid = createFileWithTimestamp(tempDir, "mid.log", Instant.now().minusSeconds(200));
            File fileNew = createFileWithTimestamp(tempDir, "new.log", Instant.now().minusSeconds(100));

            File[] files = new File[] { fileOld, fileMid, fileNew };

            // Shuffle the array to ensure the method really sorts it
            java.util.Collections.shuffle(java.util.Arrays.asList(files));

            // ----- create a remover instance ---------------------------------
            // SizeAndTimeBasedArchiveRemover needs a FileNamePattern and a
            // RollingCalendar.  For the purpose of this test the concrete values
            // are irrelevant – we only need a valid instance.
            FileNamePattern dummyPattern = new FileNamePattern("dummy-%d{yyyy-MM-dd}.log", null);
            RollingCalendar dummyCalendar = new RollingCalendar();
            SizeAndTimeBasedArchiveRemover remover =
                    new SizeAndTimeBasedArchiveRemover(dummyPattern, dummyCalendar);

            // Use reflection to make the protected method accessible
            Method descendingSort = SizeAndTimeBasedArchiveRemover.class
                    .getDeclaredMethod("descendingSort", File[].class, Instant.class);
            descendingSort.setAccessible(true);

            // ----- act -----------------------------------------------------------
            descendingSort.invoke(remover, files, Instant.now());

            // ----- assert --------------------------------------------------------
            // After sorting, the first element must be the newest file,
            // followed by the middle, then the oldest.
            assertEquals("new.log", files[0].getName());
            assertEquals("mid.log", files[1].getName());
            assertEquals("old.log", files[2].getName());

        } finally {
            // Clean up the temporary files and directory
            deleteRecursively(tempDir.toFile());
        }
    }

    /**
     * Creates an empty file with the given name inside {@code dir} and sets its
     * last‑modified time to the supplied {@code instant}.
     */
    private static File createFileWithTimestamp(Path dir, String name, Instant instant) throws IOException {
        Path filePath = dir.resolve(name);
        Files.createFile(filePath);
        File file = filePath.toFile();
        file.setLastModified(instant.toEpochMilli());
        return file;
    }

    /**
     * Recursively deletes a file or directory.
     */
    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        file.delete();
    }
}
