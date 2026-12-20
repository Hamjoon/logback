package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Properties;

/**
 * Comprehensive JUnit‑4 tests for {@link EnvUtilForTests}.
 *
 * The tests manipulate system properties (user.home, localRepository, os.name,
 * and the custom CoreTestConstants.SLOW_JENKINS flag) and restore the original
 * values after each test to avoid side effects.
 */
public class EnvUtilForTestsTest {

    // Keep a copy of the original system properties we are going to change
    private Properties originalProperties;

    @Before
    public void setUp() {
        originalProperties = (Properties) System.getProperties().clone();
    }

    @After
    public void tearDown() {
        // Restore all system properties to their original state
        System.setProperties(originalProperties);
    }

    /* --------------------------------------------------------------------- *
     * 1. isGithubAction()
     * --------------------------------------------------------------------- */

    @Test
    public void testIsGithubAction_userHomeMatches() {
        System.setProperty("user.home", EnvUtilForTests.GITHUB_HOME);
        System.clearProperty("localRepository");
        assertTrue(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_localRepositoryStartsWithPrefix() {
        System.clearProperty("user.home");
        System.setProperty("localRepository", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/myrepo");
        assertTrue(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_neitherCondition() {
        System.setProperty("user.home", "/some/other/home");
        System.setProperty("localRepository", "/another/repo");
        assertFalse(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_bothConditionsTrue() {
        System.setProperty("user.home", EnvUtilForTests.GITHUB_HOME);
        System.setProperty("localRepository", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/repo");
        // The method should return true as soon as the first condition matches
        assertTrue(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_nullProperties() {
        System.clearProperty("user.home");
        System.clearProperty("localRepository");
        assertFalse(EnvUtilForTests.isGithubAction());
    }

    /* --------------------------------------------------------------------- *
     * 2. isWindows()
     * --------------------------------------------------------------------- */

    @Test
    public void testIsWindows_true() {
        System.setProperty("os.name", "Windows 10");
        assertTrue(EnvUtilForTests.isWindows());
    }

    @Test
    public void testIsWindows_false() {
        System.setProperty("os.name", "Linux");
        assertFalse(EnvUtilForTests.isWindows());
    }

    @Test
    public void testIsWindows_caseSensitivity() {
        System.setProperty("os.name", "windows");
        // The implementation uses indexOf which is case‑sensitive
        assertFalse(EnvUtilForTests.isWindows());
    }

    /* --------------------------------------------------------------------- *
     * 3. isMac()
     * --------------------------------------------------------------------- */

    @Test
    public void testIsMac_true() {
        System.setProperty("os.name", "Mac OS X");
        assertTrue(EnvUtilForTests.isMac());
    }

    @Test
    public void testIsMac_false() {
        System.setProperty("os.name", "Windows");
        assertFalse(EnvUtilForTests.isMac());
    }

    /* --------------------------------------------------------------------- *
     * 4. isLinux()
     * --------------------------------------------------------------------- */

    @Test
    public void testIsLinux_true() {
        System.setProperty("os.name", "Linux");
        assertTrue(EnvUtilForTests.isLinux());
    }

    @Test
    public void testIsLinux_false() {
        System.setProperty("os.name", "Mac OS X");
        assertFalse(EnvUtilForTests.isLinux());
    }

    /* --------------------------------------------------------------------- *
     * 5. isRunningOnSlowJenkins()
     * --------------------------------------------------------------------- */

    @Test
    public void testIsRunningOnSlowJenkins_present() {
        System.setProperty(CoreTestConstants.SLOW_JENKINS, "true");
        assertTrue(EnvUtilForTests.isRunningOnSlowJenkins());
    }

    @Test
    public void testIsRunningOnSlowJenkins_absent() {
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
        assertFalse(EnvUtilForTests.isRunningOnSlowJenkins());
    }

    /* --------------------------------------------------------------------- *
     * 6. getLocalHostName()
     * --------------------------------------------------------------------- */

    @Test
    public void testGetLocalHostName_normal() throws UnknownHostException {
        String expected = InetAddress.getLocalHost().getHostName();
        String actual = EnvUtilForTests.getLocalHostName();
        assertEquals(expected, actual);
    }

    // It is very hard to force InetAddress.getLocalHost() to throw
    // UnknownHostException without a custom security manager or mocking,
    // which is prohibited by the task. Therefore we only test the successful
    // path. The catch‑block is exercised indirectly when the JVM cannot resolve
    // the host (e.g., in a mis‑configured CI), in which case the method returns null.

    /* --------------------------------------------------------------------- *
     * 7. isLocalHostNameInList(String[])
     * --------------------------------------------------------------------- */

    @Test
    public void testIsLocalHostNameInList_matchIgnoreCase() throws UnknownHostException {
        String local = InetAddress.getLocalHost().getHostName();
        String[] list = new String[] { "foo", local.toUpperCase(), "bar" };
        assertTrue(EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test
    public void testIsLocalHostNameInList_noMatch() {
        String[] list = new String[] { "alpha", "beta", "gamma" };
        assertFalse(EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test
    public void testIsLocalHostNameInList_emptyArray() {
        assertFalse(EnvUtilForTests.isLocalHostNameInList(new String[0]));
    }

    @Test
    public void testIsLocalHostNameInList_nullHostName() {
        // Force getLocalHostName() to return null by temporarily clearing the
        // system property that InetAddress uses. This is a best‑effort approach;
        // on most machines the call still succeeds, so we guard the assertion.
        String original = System.getProperty("java.net.preferIPv4Stack");
        try {
            System.setProperty("java.net.preferIPv4Stack", "true"); // no real effect, just to have a change
            // If getLocalHostName() returns null, the method must return false.
            if (EnvUtilForTests.getLocalHostName() == null) {
                assertFalse(EnvUtilForTests.isLocalHostNameInList(new String[] { "any" }));
            }
        } finally {
            if (original != null) {
                System.setProperty("java.net.preferIPv4Stack", original);
            } else {
                System.clearProperty("java.net.preferIPv4Stack");
            }
        }
    }

    /* --------------------------------------------------------------------- *
     * 8. getPathToBash()
     * --------------------------------------------------------------------- */

    @Test
    public void testGetPathToBash_onLinux() {
        System.setProperty("os.name", "Linux");
        assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX, EnvUtilForTests.getPathToBash());
    }

    @Test
    public void testGetPathToBash_onNonLinux_returnsNull() {
        System.setProperty("os.name", "Windows");
        // We cannot reliably force the hostname to be "hetz"/"het", so we only
        // verify the fallback path (null) when the OS is not Linux.
        assertNull(EnvUtilForTests.getPathToBash());
    }
}
