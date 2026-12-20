package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import java.io.File;
import static org.junit.Assert.assertArrayEquals;

/**
 * Tests for {@link FileFilterUtil#sortFileArrayByName(File[])}.
 */
public class FileFilterUtil_sortFileArrayByName_1_STest {

    @Test
    public void testSortFileArrayByName() {
        // Arrange: create File objects with distinct names in unsorted order.
        File fileB = new File("b.txt");
        File fileA = new File("a.txt");
        File fileC = new File("c.txt");
        File[] unsorted = new File[] { fileB, fileA, fileC };

        // Act: sort the array in‑place.
        FileFilterUtil.sortFileArrayByName(unsorted);

        // Assert: the array should now be ordered alphabetically by file name.
        File[] expected = new File[] { fileA, fileB, fileC };
        assertArrayEquals("Files should be sorted by name (a.txt, b.txt, c.txt)", expected, unsorted);
    }
}
