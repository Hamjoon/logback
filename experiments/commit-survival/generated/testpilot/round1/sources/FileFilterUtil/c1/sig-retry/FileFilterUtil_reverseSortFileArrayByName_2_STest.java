package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

public class FileFilterUtil_reverseSortFileArrayByName_2_STest {

    @Test
    public void testReverseSortFileArrayByName() {
        // Prepare an unsorted array of File objects (names only, files need not exist)
        File[] files = new File[] {
                new File("b.txt"),
                new File("a.txt"),
                new File("c.txt"),
                new File("B.txt")   // to check case‑sensitivity (lexicographic order)
        };

        // Expected order after reverse lexicographic sorting:
        // "c.txt" > "b.txt" > "a.txt" > "B.txt"
        // (String.compareTo is case‑sensitive, uppercase letters come before lowercase,
        //  therefore in descending order the lowercase names appear before the uppercase one)
        File[] expected = new File[] {
                new File("c.txt"),
                new File("b.txt"),
                new File("a.txt"),
                new File("B.txt")
        };

        // Invoke the method under test
        FileFilterUtil.reverseSortFileArrayByName(files);

        // Verify that the original array has been reordered in‑place
        assertArrayEquals("The file array should be sorted in reverse order by name",
                expected, files);

        // Additional sanity checks
        // 1. Empty array should remain empty
        File[] empty = new File[0];
        FileFilterUtil.reverseSortFileArrayByName(empty);
        assertEquals(0, empty.length);

        // 2. Single‑element array should stay unchanged
        File[] single = new File[] { new File("only.txt") };
        FileFilterUtil.reverseSortFileArrayByName(single);
        assertArrayEquals(new File[] { new File("only.txt") }, single);
    }
}
