package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import java.io.File;

/**
 * Tests for {@link FileFilterUtil#reverseSortFileArrayByName(File[])}.
 */
public class FileFilterUtil_reverseSortFileArrayByName_2_STest {

    @Test
    public void testReverseSortFileArrayByName() {
        // Arrange: create File objects with distinct names (no need to create real files on disk)
        File dir = new File(System.getProperty("java.io.tmpdir"));
        File fileA = new File(dir, "a.txt");
        File fileB = new File(dir, "b.txt");
        File fileC = new File(dir, "c.txt");

        // Unsorted order
        File[] files = new File[] { fileB, fileA, fileC };

        // Act: invoke the method under test
        FileFilterUtil.reverseSortFileArrayByName(files);

        // Assert: the array should be sorted in reverse alphabetical order by name: c, b, a
        File[] expected = new File[] { fileC, fileB, fileA };
        assertArrayEquals("Files should be sorted in reverse order by name", expected, files);
    }
}
