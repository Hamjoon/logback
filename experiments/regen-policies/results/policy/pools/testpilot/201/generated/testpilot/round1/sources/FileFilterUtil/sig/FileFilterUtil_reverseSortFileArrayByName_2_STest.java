package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class FileFilterUtil_reverseSortFileArrayByName_2_STest {

    @Test
    public void testReverseSortFileArrayByName() throws Exception {
        // Create a temporary directory to hold dummy files (no need to actually create the files on disk)
        Path tempDir = Files.createTempDirectory("logback-test-");
        try {
            // Prepare File objects with distinct names
            File fileA = new File(tempDir.toFile(), "a.txt");
            File fileB = new File(tempDir.toFile(), "b.txt");
            File fileC = new File(tempDir.toFile(), "c.txt");

            // Unsorted array (intentionally out of order)
            File[] unsorted = new File[] { fileB, fileA, fileC };

            // Invoke the method under test
            FileFilterUtil.reverseSortFileArrayByName(unsorted);

            // Expected order: reverse alphabetical by name -> c.txt, b.txt, a.txt
            File[] expected = new File[] { fileC, fileB, fileA };

            // Verify that the array has been reordered correctly
            assertArrayEquals("Files should be sorted in reverse alphabetical order by name",
                    expected, unsorted);

            // Additionally, verify that the ordering is indeed reverse of natural order
            String[] names = Arrays.stream(unsorted).map(File::getName).toArray(String[]::new);
            assertEquals("c.txt", names[0]);
            assertEquals("b.txt", names[1]);
            assertEquals("a.txt", names[2]);
        } finally {
            // Clean up the temporary directory
            Files.deleteIfExists(tempDir);
        }
    }
}
