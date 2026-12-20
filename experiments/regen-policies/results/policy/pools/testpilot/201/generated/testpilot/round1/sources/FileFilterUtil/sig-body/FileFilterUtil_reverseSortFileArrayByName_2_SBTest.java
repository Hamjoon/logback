package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

public class FileFilterUtil_reverseSortFileArrayByName_2_SBTest {

    @Test
    public void testReverseSortFileArrayByName() {
        // Arrange: create an unsorted array of File objects (names only, files need not exist)
        File[] unsorted = new File[] {
                new File("b.txt"),
                new File("a.txt"),
                new File("c.txt")
        };

        // Act: invoke the method under test
        FileFilterUtil.reverseSortFileArrayByName(unsorted);

        // Assert: the array should now be sorted in reverse alphabetical order by name
        File[] expected = new File[] {
                new File("c.txt"),
                new File("b.txt"),
                new File("a.txt")
        };
        assertArrayEquals("Files should be sorted in reverse alphabetical order", expected, unsorted);
    }
}
