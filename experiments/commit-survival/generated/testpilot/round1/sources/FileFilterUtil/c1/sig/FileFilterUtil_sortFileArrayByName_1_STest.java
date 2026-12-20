package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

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

        // Assert: the array should now be ordered by the file name lexicographically.
        File[] expected = new File[] { fileA, fileB, fileC };
        assertArrayEquals("The files should be sorted alphabetically by name", expected, unsorted);
    }
}
