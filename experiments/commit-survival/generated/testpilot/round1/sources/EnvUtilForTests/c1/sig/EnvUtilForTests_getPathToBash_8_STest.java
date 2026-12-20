package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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
        assertNotNull("Returned path must not be null", bashPath);
        assertFalse("Returned path must not be empty", bashPath.isEmpty());

        // The path should end with the executable name "bash"
        assertThat("Path should end with 'bash'", bashPath, Matchers.endsWith("bash"));

        // The file should exist and be executable on the host platform
        File bashFile = new File(bashPath);
        assertTrue("Bash executable should exist at the returned location: " + bashPath, bashFile.exists());
        assertTrue("Bash executable should be executable: " + bashPath, bashFile.canExecute());
    }
}
