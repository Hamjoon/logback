package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests for {@link FileFilterUtil#sortFileArrayByName(File[])}.
 */
public class FileFilterUtil_sortFileArrayByName_1_SBTest {

    @Test
    public void testSortFileArrayByName() {
        // Arrange: create an unsorted array of File objects (the files need not exist;
        // only the file names are used for sorting).
        File[] unsorted = new File[] {
                new File("zeta.log"),
                new File("alpha.log"),
                new File("gamma.log"),
                new File("beta.log")
        };

        // Act: sort the array by name.
        FileFilterUtil.sortFileArrayByName(unsorted);

        // Assert: the array should now be ordered alphabetically by file name.
        File[] expected = new File[] {
                new File("alpha.log"),
                new File("beta.log"),
                new File("gamma.log"),
                new File("zeta.log")
        };
        assertArrayEquals("Files should be sorted alphabetically by name", expected, unsorted);
    }
}
