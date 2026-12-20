package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileExistsPropertyDefiner_getPath_1_SBTest {

    @Test
    public void testGetPath() {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();

        // Verify that a non‑null path is returned correctly
        String expectedPath = "src/test/resources/sample.txt";
        definer.setPath(expectedPath);
        assertEquals("The getPath() method should return the path that was set.", expectedPath, definer.getPath());

        // Verify that a null path is handled correctly
        definer.setPath(null);
        assertNull("The getPath() method should return null when the path is set to null.", definer.getPath());
    }
}
