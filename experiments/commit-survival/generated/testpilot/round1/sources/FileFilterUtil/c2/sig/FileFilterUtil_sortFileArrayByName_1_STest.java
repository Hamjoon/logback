package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

public class FileFilterUtil_sortFileArrayByName_1_STest {

    @Test
    public void testSortFileArrayByName() {
        // Arrange: create an unsorted array of File objects (they need not exist on disk)
        File[] unsorted = new File[] {
                new File("zeta.log"),
                new File("alpha.log"),
                new File("gamma.log"),
                new File("beta.log")
        };

        // Act: invoke the method under test – it sorts the array in‑place
        FileFilterUtil.sortFileArrayByName(unsorted);

        // Assert: the array should now be ordered lexicographically by file name
        String[] expectedNames = new String[] {
                "alpha.log",
                "beta.log",
                "gamma.log",
                "zeta.log"
        };

        for (int i = 0; i < unsorted.length; i++) {
            assertEquals("File at index " + i + " is not sorted correctly",
                    expectedNames[i], unsorted[i].getName());
        }
    }
}
