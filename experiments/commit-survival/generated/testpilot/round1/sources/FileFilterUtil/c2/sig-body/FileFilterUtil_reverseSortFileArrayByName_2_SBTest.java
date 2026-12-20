package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link FileFilterUtil#reverseSortFileArrayByName(File[])}.
 */
public class FileFilterUtil_reverseSortFileArrayByName_2_SBTest {

    @Test
    public void testReverseSortFileArrayByName() {
        // Create File objects with distinct names. The files do not need to exist on disk.
        File alpha = new File("alpha.log");
        File beta  = new File("beta.log");
        File gamma = new File("gamma.log");

        // Arrange the array in a non‑sorted order.
        File[] unsorted = new File[] { beta, gamma, alpha };

        // Act: sort the array in reverse alphabetical order.
        FileFilterUtil.reverseSortFileArrayByName(unsorted);

        // Expected order: gamma, beta, alpha (reverse of natural order).
        File[] expected = new File[] { gamma, beta, alpha };

        // Assert that the method reordered the original array as expected.
        assertArrayEquals("The file array should be sorted in reverse alphabetical order",
                          expected, unsorted);
    }
}
