package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileExistsPropertyDefiner_getPath_1_SBTest {

    @Test
    public void testGetPath() {
        // Arrange: create the definer and set a known path
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        String expectedPath = "some/dir/example.txt";
        definer.setPath(expectedPath);

        // Act: retrieve the path via the getter
        String actualPath = definer.getPath();

        // Assert: the getter should return exactly the value that was set
        assertEquals("The getPath() method should return the path that was set via setPath()", 
                     expectedPath, actualPath);
    }
}
