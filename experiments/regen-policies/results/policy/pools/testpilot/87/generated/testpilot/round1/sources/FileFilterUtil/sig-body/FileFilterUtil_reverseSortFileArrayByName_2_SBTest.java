package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

public class FileFilterUtil_reverseSortFileArrayByName_2_SBTest {

    @Test
    public void testReverseSortFileArrayByName() {
        // Prepare files with distinct names (they need not exist on disk)
        File fileA = new File("alpha.log");
        File fileB = new File("beta.log");
        File fileC = new File("gamma.log");

        // Deliberately unsorted array
        File[] files = new File[] { fileB, fileC, fileA };

        // Invoke the method under test
        FileFilterUtil.reverseSortFileArrayByName(files);

        // Expected order: descending by name -> gamma, beta, alpha
        File[] expected = new File[] { fileC, fileB, fileA };

        // Verify that the array was sorted in‑place as expected
        assertArrayEquals("Files should be sorted in reverse alphabetical order", expected, files);
    }
}
