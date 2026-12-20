package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link EnvUtilForTests#getPathToBash()}.
 */
public class EnvUtilForTests_getPathToBash_8_STest {

    @Test
    public void testGetPathToBash() {
        // Exercise the method under test
        String bashPath = EnvUtilForTests.getPathToBash();

        // Basic sanity checks
        assertNotNull("The returned path should not be null", bashPath);
        assertFalse("The returned path should not be empty", bashPath.trim().isEmpty());

        // Verify that the path points to an existing, executable file
        File bashFile = new File(bashPath);
        assertTrue("The path should refer to an existing file: " + bashPath, bashFile.exists());
        assertTrue("The file should be executable: " + bashPath, bashFile.canExecute());

        // Platform‑specific hint: on Windows the executable is typically bash.exe,
        // on Unix‑like systems it is just bash.
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            assertTrue("On Windows the file name should end with .exe",
                    bashPath.toLowerCase().endsWith(".exe"));
        } else {
            assertTrue("On Unix-like systems the file name should end with 'bash'",
                    bashPath.endsWith("bash"));
        }
    }
}
