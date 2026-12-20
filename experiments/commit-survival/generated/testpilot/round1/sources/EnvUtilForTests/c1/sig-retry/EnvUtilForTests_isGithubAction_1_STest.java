package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Rule;
import org.junit.Test;
import org.junit.contrib.java.lang.system.EnvironmentVariables;

import static org.junit.Assert.*;

/**
 * Tests for {@link EnvUtilForTests#isGithubAction()}.
 *
 * The test uses the {@code System Rules} library to manipulate the process
 * environment in a safe way that works on all supported JDK versions (including
 * Java 9+ where reflective access to {@code java.lang.ProcessEnvironment} is
 * prohibited by the module system).
 */
public class EnvUtilForTests_isGithubAction_1_STest {

    @Rule
    public final EnvironmentVariables env = new EnvironmentVariables();

    @Test
    public void testIsGithubAction() {
        // 1. Variable present with a truthy value → should be true.
        env.set("GITHUB_ACTIONS", "true");
        assertTrue(
                "Expected isGithubAction() to be true when GITHUB_ACTIONS='true'",
                EnvUtilForTests.isGithubAction());

        // 2. Variable present with a falsy value → should be false.
        env.set("GITHUB_ACTIONS", "false");
        assertFalse(
                "Expected isGithubAction() to be false when GITHUB_ACTIONS='false'",
                EnvUtilForTests.isGithubAction());

        // 3. Variable removed → should be false.
        env.clear("GITHUB_ACTIONS");
        assertFalse(
                "Expected isGithubAction() to be false when GITHUB_ACTIONS is absent",
                EnvUtilForTests.isGithubAction());
    }
}
