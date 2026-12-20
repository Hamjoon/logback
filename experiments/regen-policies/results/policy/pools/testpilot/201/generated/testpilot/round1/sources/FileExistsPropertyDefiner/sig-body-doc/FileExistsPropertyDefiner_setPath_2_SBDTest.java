package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileExistsPropertyDefiner_setPath_2_SBDTest {

    @Test
    public void testSetPath() {
        // Arrange
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        String expectedPath = "src/test/resources/sample.txt";

        // Act
        definer.setPath(expectedPath);

        // Assert
        assertEquals("The path set via setPath should be retrievable via getPath",
                     expectedPath, definer.getPath());

        // Additional check for null handling
        definer.setPath(null);
        assertNull("Setting a null path should result in a null value from getPath",
                   definer.getPath());
    }
}
