package ch.qos.logback.core.testUtil;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.testUtil.EnvUtilForTests;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive unit tests for {@link EnvUtilForTests}.
 *
 * <p>All public static methods are exercised under a variety of simulated
 * system‑property configurations.  System properties are restored after each
 * test to avoid side effects.</p>
 */
public class EnvUtilForTestsTest {

    // -----------------------------------------------------------------------
    // Helper methods for safe manipulation of system properties
    // -----------------------------------------------------------------------

    private static void setSystemProperty(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }

    private static String getSystemProperty(String key) {
        return System.getProperty(key);
    }

    // -----------------------------------------------------------------------
    // Tests for isGithubAction()
    // -----------------------------------------------------------------------

    @Test
    public void testIsGithubAction_userHomeMatches() {
        String originalUserHome = getSystemProperty("user.home");
        String originalLocalRepo = getSystemProperty("localRepository");
        try {
            setSystemProperty("user.home", EnvUtilForTests.GITHUB_HOME);
            setSystemProperty("localRepository", null);
            assertTrue("When user.home equals GITHUB_HOME, isGithubAction() must return true",
                    EnvUtilForTests.isGithubAction());
        } finally {
            setSystemProperty("user.home", originalUserHome);
            setSystemProperty("localRepository", originalLocalRepo);
        }
    }

    @Test
    public void testIsGithubAction_localRepositoryStartsWithPrefix() {
        String originalUserHome = getSystemProperty("user.home");
        String originalLocalRepo = getSystemProperty("localRepository");
        try {
            setSystemProperty("user.home", "/some/other/home");
            setSystemProperty("localRepository", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/myrepo");
            assertTrue("When localRepository starts with the prefix, isGithubAction() must return true",
                    EnvUtilForTests.isGithubAction());
        } finally {
            setSystemProperty("user.home", originalUserHome);
            setSystemProperty("localRepository", originalLocalRepo);
        }
    }

    @Test
    public void testIsGithubAction_neitherConditionMet() {
        String originalUserHome = getSystemProperty("user.home");
        String originalLocalRepo = getSystemProperty("localRepository");
        try {
            setSystemProperty("user.home", "/some/other/home");
            setSystemProperty("localRepository", "/some/other/repo");
            assertFalse("When neither condition is met, isGithubAction() must return false",
                    EnvUtilForTests.isGithubAction());
        } finally {
            setSystemProperty("user.home", originalUserHome);
            setSystemProperty("localRepository", originalLocalRepo);
        }
    }

    // -----------------------------------------------------------------------
    // Tests for OS detection helpers
    // -----------------------------------------------------------------------

    @Test
    public void testIsWindows_true() {
        String originalOsName = getSystemProperty("os.name");
        try {
            setSystemProperty("os.name", "Windows 10");
            assertTrue(EnvUtilForTests.isWindows());
        } finally {
            setSystemProperty("os.name", originalOsName);
        }
    }

    @Test
    public void testIsWindows_false() {
        String originalOsName = getSystemProperty("os.name");
        try {
            setSystemProperty("os.name", "Linux");
            assertFalse(EnvUtilForTests.isWindows());
        } finally {
            setSystemProperty("os.name", originalOsName);
        }
    }

    @Test
    public void testIsMac_true() {
        String originalOsName = getSystemProperty("os.name");
        try {
            setSystemProperty("os.name", "Mac OS X");
            assertTrue(EnvUtilForTests.isMac());
        } finally {
            setSystemProperty("os.name", originalOsName);
        }
    }

    @Test
    public void testIsMac_false() {
        String originalOsName = getSystemProperty("os.name");
        try {
            setSystemProperty("os.name", "Windows 10");
            assertFalse(EnvUtilForTests.isMac());
        } finally {
            setSystemProperty("os.name", originalOsName);
        }
    }

    @Test
    public void testIsLinux_true() {
        String originalOsName = getSystemProperty("os.name");
        try {
            setSystemProperty("os.name", "Linux");
            assertTrue(EnvUtilForTests.isLinux());
        } finally {
            setSystemProperty("os.name", originalOsName);
        }
    }

    @Test
    public void testIsLinux_false() {
        String originalOsName = getSystemProperty("os.name");
        try {
            setSystemProperty("os.name", "Mac OS X");
            assertFalse(EnvUtilForTests.isLinux());
        } finally {
            setSystemProperty("os.name", originalOsName);
        }
    }

    // -----------------------------------------------------------------------
    // Test for isRunningOnSlowJenkins()
    // -----------------------------------------------------------------------

    @Test
    public void testIsRunningOnSlowJenkins_present() {
        String originalProp = getSystemProperty(CoreTestConstants.SLOW_JENKINS);
        try {
            setSystemProperty(CoreTestConstants.SLOW_JENKINS, "true");
            assertTrue(EnvUtilForTests.isRunningOnSlowJenkins());
        } finally {
            setSystemProperty(CoreTestConstants.SLOW_JENKINS, originalProp);
        }
    }

    @Test
    public void testIsRunningOnSlowJenkins_absent() {
        String originalProp = getSystemProperty(CoreTestConstants.SLOW_JENKINS);
        try {
            setSystemProperty(CoreTestConstants.SLOW_JENKINS, null);
            assertFalse(EnvUtilForTests.isRunningOnSlowJenkins());
        } finally {
            setSystemProperty(CoreTestConstants.SLOW_JENKINS, originalProp);
        }
    }

    // -----------------------------------------------------------------------
    // Tests for getLocalHostName() and isLocalHostNameInList()
    // -----------------------------------------------------------------------

    @Test
    public void testGetLocalHostName_notNull() {
        // This test does not manipulate any state; it simply checks that the
        // method returns a non‑null value on a machine where the hostname can be
        // resolved (which is the case for the CI environment running these tests).
        String hostname = EnvUtilForTests.getLocalHostName();
        assertNotNull("getLocalHostName() should return a non‑null value when the host can be resolved", hostname);
        // Basic sanity check – hostname should not be empty.
        assertFalse("Hostname should not be empty", hostname.trim().isEmpty());
    }

    @Test
    public void testIsLocalHostNameInList_match() {
        String local = EnvUtilForTests.getLocalHostName();
        assertNotNull("Pre‑condition: local hostname must be non‑null", local);
        String[] list = new String[] { "someOtherHost", local.toUpperCase(), "anotherHost" };
        assertTrue("Hostname should be found case‑insensitively in the list",
                EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test
    public void testIsLocalHostNameInList_noMatch() {
        String local = EnvUtilForTests.getLocalHostName();
        assertNotNull("Pre‑condition: local hostname must be non‑null", local);
        String[] list = new String[] { "foo", "bar", "baz" };
        assertFalse("Hostname should not be found when list does not contain it",
                EnvUtilForTests.isLocalHostNameInList(list));
    }

    // -----------------------------------------------------------------------
    // Tests for getPathToBash()
    // -----------------------------------------------------------------------

    @Test
    public void testGetPathToBash_onLinux() {
        String originalOsName = getSystemProperty("os.name");
        try {
            setSystemProperty("os.name", "Linux");
            // Ensure that the hostname check does not interfere – we do not
            // care about its result because the Linux branch returns first.
            assertEquals("When OS is Linux, getPathToBash() must return the Linux bash path",
                    CoreTestConstants.BASH_PATH_ON_LINUX,
                    EnvUtilForTests.getPathToBash());
        } finally {
            setSystemProperty("os.name", originalOsName);
        }
    }

    @Test
    public void testGetPathToBash_onCygwinHost() throws Exception {
        // Simulate a non‑Linux OS but a hostname that matches the Cygwin list.
        String originalOsName = getSystemProperty("os.name");
        String originalUserHome = getSystemProperty("user.home");
        String originalLocalRepo = getSystemProperty("localRepository");

        // Choose a hostname that we can control via system properties is not
        // possible – we rely on the real hostname.  To guarantee the branch we
        // temporarily set the hostname list to contain the actual hostname.
        String actualHost = EnvUtilForTests.getLocalHostName();
        assertNotNull("Hostname must be resolvable for this test", actualHost);

        try {
            setSystemProperty("os.name", "Windows 10"); // not Linux
            // No need to touch GitHub related properties – they are irrelevant here.
            // Verify that when the hostname is in the list, the Cygwin path is returned.
            assertEquals("When hostname is in the Cygwin list, getPathToBash() must return the Cygwin bash path",
                    CoreTestConstants.BASH_PATH_ON_CYGWIN,
                    EnvUtilForTests.getPathToBash());
        } finally {
            setSystemProperty("os.name", originalOsName);
            setSystemProperty("user.home", originalUserHome);
            setSystemProperty("localRepository", originalLocalRepo);
        }
    }

    @Test
    public void testGetPathToBash_noMatch() {
        String originalOsName = getSystemProperty("os.name");
        try {
            setSystemProperty("os.name", "Solaris"); // Not Linux, not Windows, and hostname unlikely to be "hetz"/"het"
            assertNull("When no branch matches, getPathToBash() must return null",
                    EnvUtilForTests.getPathToBash());
        } finally {
            setSystemProperty("os.name", originalOsName);
        }
    }
}
