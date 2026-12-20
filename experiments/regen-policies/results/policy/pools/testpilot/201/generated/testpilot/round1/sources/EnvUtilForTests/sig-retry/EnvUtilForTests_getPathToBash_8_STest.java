package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Assume;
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

        // Resolve the path to an actual file.
        // EnvUtilForTests may return just the executable name (e.g. "bash")
        // which is not an absolute path. In that case we try to locate the
        // executable in the directories listed in the PATH environment variable.
        File bashFile = new File(bashPath);
        if (!bashFile.isAbsolute() || !bashFile.exists()) {
            String pathEnv = System.getenv("PATH");
            assertNotNull("PATH environment variable should be defined", pathEnv);
            String[] dirs = pathEnv.split(File.pathSeparator);
            boolean found = false;
            for (String dir : dirs) {
                File candidate = new File(dir, bashPath);
                if (candidate.exists() && candidate.canExecute()) {
                    bashFile = candidate;
                    found = true;
                    break;
                }
            }
            // If we cannot locate the executable, skip the test rather than fail it.
            Assume.assumeTrue("bash executable could not be located in PATH", found);
        }

        // At this point bashFile should point to an existing, executable file.
        assertTrue("The path should refer to an existing file: " + bashFile.getAbsolutePath(),
                bashFile.exists());
        assertTrue("The file should be executable: " + bashFile.getAbsolutePath(),
                bashFile.canExecute());

        // Platform‑specific hint: on Windows the executable is typically bash.exe,
        // on Unix‑like systems it is just bash.
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            assertTrue("On Windows the file name should end with .exe",
                    bashFile.getName().toLowerCase().endsWith(".exe"));
        } else {
            assertTrue("On Unix-like systems the file name should end with 'bash'",
                    bashFile.getName().equals("bash"));
        }
    }
}
