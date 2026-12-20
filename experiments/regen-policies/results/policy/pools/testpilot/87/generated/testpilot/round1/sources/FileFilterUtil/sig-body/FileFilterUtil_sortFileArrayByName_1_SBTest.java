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
        // Prepare an unsorted array of File objects (only the name matters for sorting)
        File[] files = new File[] {
                new File("b.txt"),
                new File("c.txt"),
                new File("a.txt")
        };

        // Invoke the method under test
        FileFilterUtil.sortFileArrayByName(files);

        // Verify that the array is now sorted alphabetically by file name
        assertEquals("a.txt", files[0].getName());
        assertEquals("b.txt", files[1].getName());
        assertEquals("c.txt", files[2].getName());
    }
}
