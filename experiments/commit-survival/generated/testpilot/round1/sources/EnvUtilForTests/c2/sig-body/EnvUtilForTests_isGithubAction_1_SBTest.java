package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isGithubAction_1_SBTest {

    @Test
    public void testIsGithubAction() {
        // Preserve original system properties so we can restore them after the test
        String originalUserHome = System.getProperty("user.home");
        String originalLocalRepository = System.getProperty("localRepository");

        try {
            // -----------------------------------------------------------------
            // 1️⃣  user.home equals GITHUB_HOME  → should return true
            // -----------------------------------------------------------------
            System.setProperty("user.home", EnvUtilForTests.GITHUB_HOME);
            System.clearProperty("localRepository");
            assertTrue("Expected true when user.home equals GITHUB_HOME", EnvUtilForTests.isGithubAction());

            // -----------------------------------------------------------------
            // 2️⃣  localRepository starts with LOCAL_REPOSITORY_PREFIX → should return true
            // -----------------------------------------------------------------
            System.setProperty("user.home", "someOtherHome");
            System.setProperty("localRepository", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "dummy/path");
            assertTrue("Expected true when localRepository starts with LOCAL_REPOSITORY_PREFIX",
                    EnvUtilForTests.isGithubAction());

            // -----------------------------------------------------------------
            // 3️⃣  Neither condition met → should return false
            // -----------------------------------------------------------------
            System.setProperty("user.home", "someOtherHome");
            System.setProperty("localRepository", "/some/regular/path");
            assertFalse("Expected false when neither condition is satisfied",
                    EnvUtilForTests.isGithubAction());

        } finally {
            // Restore original system properties to avoid side‑effects for other tests
            if (originalUserHome != null) {
                System.setProperty("user.home", originalUserHome);
            } else {
                System.clearProperty("user.home");
            }

            if (originalLocalRepository != null) {
                System.setProperty("localRepository", originalLocalRepository);
            } else {
                System.clearProperty("localRepository");
            }
        }
    }
}
