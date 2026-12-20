package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isGithubAction_1_STest {

    @Test
    public void testIsGithubAction() {
        // Preserve any existing value so we can restore it after the test
        String original = System.getenv("GITHUB_ACTIONS");

        try {
            // 1. When the variable is not defined, the method should return false
            EnvUtilForTests.setEnv("GITHUB_ACTIONS", null);
            assertFalse("Expected false when GITHUB_ACTIONS is not set", EnvUtilForTests.isGithubAction());

            // 2. When the variable is set to a truthy value, the method should return true
            EnvUtilForTests.setEnv("GITHUB_ACTIONS", "true");
            assertTrue("Expected true when GITHUB_ACTIONS='true'", EnvUtilForTests.isGithubAction());

            // 3. When the variable is set to a falsy value, the method should return false
            EnvUtilForTests.setEnv("GITHUB_ACTIONS", "false");
            assertFalse("Expected false when GITHUB_ACTIONS='false'", EnvUtilForTests.isGithubAction());
        } finally {
            // Restore the original environment variable (or clear it if it was absent)
            EnvUtilForTests.setEnv("GITHUB_ACTIONS", original);
        }
    }
}
