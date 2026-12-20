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
        // Prepare a set of files with distinct names in a non‑sorted order.
        File fileA = new File("alpha");
        File fileB = new File("beta");
        File fileC = new File("gamma");
        File[] files = new File[] { fileA, fileC, fileB }; // deliberately shuffled

        // Invoke the method under test.
        FileFilterUtil.reverseSortFileArrayByName(files);

        // Expected order is reverse (descending) lexical order: gamma, beta, alpha.
        File[] expected = new File[] { fileC, fileB, fileA };

        // Verify that the original array has been reordered in‑place.
        assertArrayEquals("Files should be sorted in reverse alphabetical order", expected, files);
    }
}
