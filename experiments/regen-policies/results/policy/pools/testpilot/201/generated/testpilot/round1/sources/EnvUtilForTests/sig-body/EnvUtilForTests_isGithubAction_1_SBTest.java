package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isGithubAction_1_SBTest {

    @Test
    public void testIsGithubAction() {
        // Preserve original system properties
        String originalUserHome = System.getProperty("user.home");
        String originalLocalRepo = System.getProperty("localRepository");

        try {
            // -----------------------------------------------------------------
            // 1) Github home detection (user.home equals GITHUB_HOME)
            // -----------------------------------------------------------------
            System.setProperty("user.home", EnvUtilForTests.GITHUB_HOME);
            System.clearProperty("localRepository");
            assertTrue("Should be true when user.home equals GITHUB_HOME", EnvUtilForTests.isGithubAction());

            // -----------------------------------------------------------------
            // 2) Local repository detection (starts with LOCAL_REPOSITORY_PREFIX)
            // -----------------------------------------------------------------
            System.setProperty("user.home", "someOtherHome");
            System.setProperty("localRepository", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "my-repo");
            assertTrue("Should be true when localRepository starts with the prefix", EnvUtilForTests.isGithubAction());

            // -----------------------------------------------------------------
            // 3) Neither condition met -> should be false
            // -----------------------------------------------------------------
            System.setProperty("user.home", "someOtherHome");
            System.setProperty("localRepository", "/some/regular/path");
            assertFalse("Should be false when neither condition matches", EnvUtilForTests.isGithubAction());

        } finally {
            // Restore original system properties to avoid side‑effects for other tests
            if (originalUserHome != null) {
                System.setProperty("user.home", originalUserHome);
            } else {
                System.clearProperty("user.home");
            }

            if (originalLocalRepo != null) {
                System.setProperty("localRepository", originalLocalRepo);
            } else {
                System.clearProperty("localRepository");
            }
        }
    }
}
