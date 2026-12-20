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
            // 1) GitHub action detected via user.home == GITHUB_HOME
            // -----------------------------------------------------------------
            System.setProperty("user.home", EnvUtilForTests.GITHUB_HOME);
            System.clearProperty("localRepository"); // irrelevant for this case
            assertTrue("Should be true when user.home equals GITHUB_HOME",
                    EnvUtilForTests.isGithubAction());

            // -----------------------------------------------------------------
            // 2) GitHub action detected via localRepository starting with prefix
            // -----------------------------------------------------------------
            System.setProperty("user.home", "some/other/home");
            System.setProperty("localRepository", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "my-repo");
            assertTrue("Should be true when localRepository starts with LOCAL_REPOSITORY_PREFIX",
                    EnvUtilForTests.isGithubAction());

            // -----------------------------------------------------------------
            // 3) Not a GitHub action (neither condition matches)
            // -----------------------------------------------------------------
            System.setProperty("user.home", "some/other/home");
            System.setProperty("localRepository", "/some/normal/path");
            assertFalse("Should be false when neither condition matches",
                    EnvUtilForTests.isGithubAction());

            // -----------------------------------------------------------------
            // 4) Edge case: localRepository is null
            // -----------------------------------------------------------------
            System.setProperty("user.home", "some/other/home");
            System.clearProperty("localRepository");
            assertFalse("Should be false when localRepository is null and user.home is not GITHUB_HOME",
                    EnvUtilForTests.isGithubAction());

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
