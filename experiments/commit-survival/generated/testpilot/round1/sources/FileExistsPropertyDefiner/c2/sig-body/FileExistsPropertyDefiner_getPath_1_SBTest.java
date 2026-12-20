package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileExistsPropertyDefiner_getPath_1_SBTest {

    @Test
    public void testGetPath() {
        // Create an instance of the class under test
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();

        // By default the path should be null
        assertNull("Path should be null before it is set", definer.getPath());

        // Define a sample path and set it
        String samplePath = "/tmp/sample-file.txt";
        definer.setPath(samplePath);

        // Verify that getPath returns exactly the value that was set
        assertEquals("getPath should return the value set via setPath", samplePath, definer.getPath());
    }
}
