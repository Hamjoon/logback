package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import java.io.File;
import java.io.IOException;

public class FileExistsPropertyDefiner_setPath_2_SBDTest {

    @Test
    public void testSetPath() throws IOException {
        // ----- arrange: create a real temporary file -----
        File existingFile = File.createTempFile("logback-test", ".tmp");
        existingFile.deleteOnExit(); // ensure cleanup
        String existingPath = existingFile.getAbsolutePath();

        // ----- arrange: define a path that does NOT exist -----
        File nonExistingFile = new File(existingFile.getParentFile(),
                "nonexistent-" + System.nanoTime() + ".tmp");
        String nonExistingPath = nonExistingFile.getAbsolutePath();

        // ----- act & assert: verify behaviour for an existing file -----
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(existingPath);
        assertEquals("true", definer.getPropertyValue());

        // ----- act & assert: verify behaviour for a non‑existing file -----
        definer.setPath(nonExistingPath);
        assertEquals("false", definer.getPropertyValue());
    }
}
