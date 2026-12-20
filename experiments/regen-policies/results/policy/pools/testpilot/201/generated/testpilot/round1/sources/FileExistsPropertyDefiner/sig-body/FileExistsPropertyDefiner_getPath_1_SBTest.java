package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileExistsPropertyDefiner_getPath_1_SBTest {

    @Test
    public void testGetPath() {
        // Create an instance of the class under test
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();

        // Verify the default value is null
        assertNull("Path should be null before it is set", definer.getPath());

        // Set a sample path
        String samplePath = "src/test/resources/sample.txt";
        definer.setPath(samplePath);

        // Verify that getPath returns the value that was set
        assertEquals("Path should be returned exactly as set", samplePath, definer.getPath());
    }
}
