package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link EnvUtilForTests#isGithubAction()}.
 *
 * <p>This version uses the helper methods provided by {@link EnvUtilForTests}
 * to manipulate environment variables instead of performing reflective hacks
 * that are blocked by the Java module system.</p>
 */
public class EnvUtilForTests_isGithubAction_1_STest {

    @Before
    public void setUp() {
        // make sure the variable is not present before each test
        EnvUtilForTests.clearEnv("GITHUB_ACTIONS");
    }

    @After
    public void tearDown() {
        // clean up after each test
        EnvUtilForTests.clearEnv("GITHUB_ACTIONS");
    }

    @Test
    public void testIsGithubAction() {
        // 1. Variable absent – expect false
        assertFalse(
                "When GITHUB_ACTIONS is not defined, isGithubAction() should return false",
                EnvUtilForTests.isGithubAction());

        // 2. Variable set to \"true\" – expect true
        EnvUtilForTests.setEnv("GITHUB_ACTIONS", "true");
        assertTrue(
                "When GITHUB_ACTIONS='true', isGithubAction() should return true",
                EnvUtilForTests.isGithubAction());

        // 3. Variable set to \"false\" – expect false
        EnvUtilForTests.setEnv("GITHUB_ACTIONS", "false");
        assertFalse(
                "When GITHUB_ACTIONS='false', isGithubAction() should return false",
                EnvUtilForTests.isGithubAction());
    }
}
