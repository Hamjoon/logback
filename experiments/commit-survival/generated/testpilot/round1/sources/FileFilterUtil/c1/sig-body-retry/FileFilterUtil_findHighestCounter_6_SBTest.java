package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;

/**
 * Tests for {@link FileFilterUtil#findHighestCounter(File[], String)}.
 *
 * The original test included a non‑matching file in the array, but the
 * implementation of {@code findHighestCounter} validates that every file
 * matches the supplied regular expression and throws an {@link IllegalStateException}
 * otherwise.  The test has therefore been split into two parts:
 *
 * <ul>
 *   <li>verify the correct highest counter is returned when all files match;</li>
 *   <li>verify that an {@code IllegalStateException} is thrown when a non‑matching
 *       file is present.</li>
 * </ul>
 */
public class FileFilterUtil_findHighestCounter_6_SBTest {

    @Test
    public void testFindHighestCounter_AllMatchingFiles() throws IOException {
        // Create a temporary directory to hold the test files
        Path tempDir = Files.createTempDirectory("FileFilterUtilTest");
        try {
            // Files that match the stem regex "logfile\.(\d+)\.txt"
            File f1 = Files.createFile(tempDir.resolve("logfile.3.txt")).toFile();
            File f2 = Files.createFile(tempDir.resolve("logfile.7.txt")).toFile();
            File f3 = Files.createFile(tempDir.resolve("logfile.2.txt")).toFile();

            File[] fileArray = new File[] { f1, f2, f3 };

            // The regex contains a capturing group for the numeric counter
            String stemRegex = "logfile\\.(\\d+)\\.txt";

            int highest = FileFilterUtil.findHighestCounter(fileArray, stemRegex);

            // The highest counter among the matching files is 7
            assertEquals(7, highest);

            // Verify behaviour when the array is empty – should return Integer.MIN_VALUE
            int emptyResult = FileFilterUtil.findHighestCounter(new File[0], stemRegex);
            assertEquals(Integer.MIN_VALUE, emptyResult);
        } finally {
            // Clean up the temporary files and directory
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }

    @Test(expected = IllegalStateException.class)
    public void testFindHighestCounter_NonMatchingFileThrows() throws IOException {
        // Create a temporary directory to hold the test files
        Path tempDir = Files.createTempDirectory("FileFilterUtilTestNonMatching");
        try {
            // One matching file
            File matching = Files.createFile(tempDir.resolve("logfile.1.txt")).toFile();
            // One non‑matching file – the method is expected to reject this
            File nonMatching = Files.createFile(tempDir.resolve("otherfile.txt")).toFile();

            File[] fileArray = new File[] { matching, nonMatching };
            String stemRegex = "logfile\\.(\\d+)\\.txt";

            // This call should throw IllegalStateException because of the non‑matching file
            FileFilterUtil.findHighestCounter(fileArray, stemRegex);
        } finally {
            // Clean up the temporary files and directory
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
