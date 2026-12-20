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
        // Invoke the method under test
        String bashPath = EnvUtilForTests.getPathToBash();

        // The method should never return null – it must either locate bash or return a sensible default.
        assertNotNull("Path to bash should not be null", bashPath);

        // The returned string should end with the executable name "bash".
        assertThat("Path should end with 'bash'", bashPath, Matchers.endsWith("bash"));

        // The path should point to an existing, executable file.
        File bashFile = new File(bashPath);
        assertTrue("Bash executable should exist at the reported location", bashFile.isFile());
        assertTrue("Bash executable should be executable", bashFile.canExecute());
    }
}
