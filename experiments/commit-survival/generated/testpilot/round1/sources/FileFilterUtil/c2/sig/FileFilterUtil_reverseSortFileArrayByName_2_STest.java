package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * Tests for {@link FileFilterUtil#reverseSortFileArrayByName(File[])}.
 */
public class FileFilterUtil_reverseSortFileArrayByName_2_STest {

    @Test
    public void testReverseSortFileArrayByName() throws Exception {
        // Create a temporary directory to hold the test files
        Path tempDir = Files.createTempDirectory("FileFilterUtilTest");
        try {
            // Create three files with distinct names
            File fileA = Files.createFile(tempDir.resolve("a.txt")).toFile();
            File fileB = Files.createFile(tempDir.resolve("b.txt")).toFile();
            File fileC = Files.createFile(tempDir.resolve("c.txt")).toFile();

            // Put them in a deliberately unsorted order
            File[] unsorted = new File[] { fileB, fileC, fileA };

            // Invoke the method under test
            FileFilterUtil.reverseSortFileArrayByName(unsorted);

            // Expected order is reverse alphabetical by file name: c, b, a
            File[] expected = new File[] { fileC, fileB, fileA };
            assertArrayEquals("Files should be sorted in reverse alphabetical order by name",
                    expected, unsorted);
        } finally {
            // Clean up the temporary files and directory
            try (Stream<Path> walk = Files.walk(tempDir)) {
                walk.sorted(Comparator.reverseOrder())
                    .forEach(p -> p.toFile().delete());
            }
        }
    }
}
