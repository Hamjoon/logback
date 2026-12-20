package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.File;

public class FileFilterUtil_sortFileArrayByName_1_STest {

    @Test
    public void testSortFileArrayByName() {
        // Create mock File objects with predefined names
        File fileZ = Mockito.mock(File.class);
        Mockito.when(fileZ.getName()).thenReturn("z.txt");

        File fileA = Mockito.mock(File.class);
        Mockito.when(fileA.getName()).thenReturn("a.txt");

        File fileM = Mockito.mock(File.class);
        Mockito.when(fileM.getName()).thenReturn("m.txt");

        // Unsorted array
        File[] files = new File[] { fileZ, fileA, fileM };

        // Invoke the method under test
        FileFilterUtil.sortFileArrayByName(files);

        // Verify that the array is now sorted alphabetically by file name
        assertEquals("a.txt", files[0].getName());
        assertEquals("m.txt", files[1].getName());
        assertEquals("z.txt", files[2].getName());
    }
}
