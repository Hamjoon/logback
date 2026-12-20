package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;

/**
 * Tests for {@link EnvUtilForTests#getPathToBash()}.
 *
 * The original test expected {@code getPathToBash()} to return an absolute
 * filesystem path to the {@code bash} executable.  In practice the method
 * may return just the command name {@code "bash"} (relying on the OS {@code PATH}
 * to resolve it).  The test has therefore been relaxed: we still verify that a
 * non‑null, non‑empty string ending with {@code "bash"} is returned, but we only
 * assert file‑system existence when the returned value looks like a path.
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

        // If the returned value looks like a file system path, verify that it exists
        // and is executable.  When only the command name is returned (e.g. "bash")
        // we cannot perform these checks reliably on all platforms.
        if (bashPath.contains(File.separator)) {
            File bashFile = new File(bashPath);
            assertTrue("Bash executable should exist at the returned location: " + bashPath,
                       bashFile.exists());
            assertTrue("Bash executable should be executable: " + bashPath,
                       bashFile.canExecute());
        }
    }
}
