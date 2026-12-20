package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EnvUtilForTestsTest {

    private Map<String, String> originalProperties = new HashMap<>();

    private void saveProperty(String key) {
        originalProperties.put(key, System.getProperty(key));
    }

    private void restoreProperty(String key) {
        String original = originalProperties.get(key);
        if (original == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, original);
        }
    }

    @Before
    public void setUp() {
        // Save all properties we are going to tamper with
        saveProperty("user.home");
        saveProperty("localRepository");
        saveProperty("os.name");
        saveProperty(CoreTestConstants.SLOW_JENKINS);
    }

    @After
    public void tearDown() {
        // Restore the original values
        restoreProperty("user.home");
        restoreProperty("localRepository");
        restoreProperty("os.name");
        restoreProperty(CoreTestConstants.SLOW_JENKINS);
    }

    // -----------------------------------------------------------------------
    // Tests for isGithubAction()
    // -----------------------------------------------------------------------

    @Test
    public void testIsGithubAction_userHomeMatches() {
        System.setProperty("user.home", EnvUtilForTests.GITHUB_HOME);
        System.clearProperty("localRepository");
        assertTrue("Should detect GitHub Action when user.home matches", EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_localRepositoryMatches() {
        System.setProperty("user.home", "/some/other/home");
        System.setProperty("localRepository", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/my-repo");
        assertTrue("Should detect GitHub Action when localRepository starts with prefix", EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_noMatch() {
        System.setProperty("user.home", "/some/other/home");
        System.setProperty("localRepository", "/some/other/repo");
        assertFalse("Should not detect GitHub Action when neither condition matches", EnvUtilForTests.isGithubAction());
    }

    // -----------------------------------------------------------------------
    // Tests for OS detection helpers
    // -----------------------------------------------------------------------

    @Test
    public void testIsWindows_true() {
        System.setProperty("os.name", "Windows 10");
        assertTrue("isWindows should be true on Windows OS name", EnvUtilForTests.isWindows());
        assertFalse("isMac should be false on Windows OS name", EnvUtilForTests.isMac());
        assertFalse("isLinux should be false on Windows OS name", EnvUtilForTests.isLinux());
    }

    @Test
    public void testIsMac_true() {
        System.setProperty("os.name", "Mac OS X");
        assertTrue("isMac should be true on Mac OS name", EnvUtilForTests.isMac());
        assertFalse("isWindows should be false on Mac OS name", EnvUtilForTests.isWindows());
        assertFalse("isLinux should be false on Mac OS name", EnvUtilForTests.isLinux());
    }

    @Test
    public void testIsLinux_true() {
        System.setProperty("os.name", "Linux");
        assertTrue("isLinux should be true on Linux OS name", EnvUtilForTests.isLinux());
        assertFalse("isWindows should be false on Linux OS name", EnvUtilForTests.isWindows());
        assertFalse("isMac should be false on Linux OS name", EnvUtilForTests.isMac());
    }

    // -----------------------------------------------------------------------
    // Test for isRunningOnSlowJenkins()
    // -----------------------------------------------------------------------

    @Test
    public void testIsRunningOnSlowJenkins_present() {
        System.setProperty(CoreTestConstants.SLOW_JENKINS, "true");
        assertTrue("Should be true when slow Jenkins property is set", EnvUtilForTests.isRunningOnSlowJenkins());
    }

    @Test
    public void testIsRunningOnSlowJenkins_absent() {
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
        assertFalse("Should be false when slow Jenkins property is absent", EnvUtilForTests.isRunningOnSlowJenkins());
    }

    // -----------------------------------------------------------------------
    // Tests for host name utilities
    // -----------------------------------------------------------------------

    @Test
    public void testGetLocalHostName_notNull() {
        String hostName = EnvUtilForTests.getLocalHostName();
        assertNotNull("Local host name should not be null (environment dependent)", hostName);
        // The host name returned by InetAddress.getLocalHost() should be non‑empty
        assertFalse("Local host name should not be empty", hostName.isEmpty());
    }

    @Test
    public void testIsLocalHostNameInList_match() {
        String localHost = EnvUtilForTests.getLocalHostName();
        assertNotNull("Pre‑condition: local host name must be non‑null", localHost);
        // Include the actual host name in the list – method should return true
        String[] list = new String[] { "someOtherHost", localHost, "anotherHost" };
        assertTrue("Host name should be found in the list (case‑insensitive)", EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test
    public void testIsLocalHostNameInList_noMatch() {
        String localHost = EnvUtilForTests.getLocalHostName();
        assertNotNull("Pre‑condition: local host name must be non‑null", localHost);
        // List that does NOT contain the local host name
        String[] list = new String[] { "foo", "bar", "baz" };
        assertFalse("Host name should NOT be found in the list", EnvUtilForTests.isLocalHostNameInList(list));
    }

    // -----------------------------------------------------------------------
    // Tests for getPathToBash()
    // -----------------------------------------------------------------------

    @Test
    public void testGetPathToBash_onLinux() {
        System.setProperty("os.name", "Linux");
        String path = EnvUtilForTests.getPathToBash();
        assertEquals("On Linux the Bash path should be CoreTestConstants.BASH_PATH_ON_LINUX",
                CoreTestConstants.BASH_PATH_ON_LINUX, path);
    }

    @Test
    public void testGetPathToBash_notLinuxAndHostNotInList() {
        // Simulate a non‑Linux OS (e.g., Windows). The host name is unlikely to be "hetz" or "het".
        System.setProperty("os.name", "Windows 10");
        String path = EnvUtilForTests.getPathToBash();
        assertNull("When not Linux and host name not in list, getPathToBash should return null", path);
    }

    // -----------------------------------------------------------------------
    // Additional sanity checks for combined logic
    // -----------------------------------------------------------------------

    @Test
    public void testCombinedOsDetection() {
        System.setProperty("os.name", "Mac OS X");
        assertFalse("isWindows should be false on Mac", EnvUtilForTests.isWindows());
        assertTrue("isMac should be true on Mac", EnvUtilForTests.isMac());
        assertFalse("isLinux should be false on Mac", EnvUtilForTests.isLinux());
    }

    @Test
    public void testGithubActionDoesNotAffectOsDetection() {
        // Ensure that setting GitHub‑related properties does not interfere with OS detection
        System.setProperty("user.home", EnvUtilForTests.GITHUB_HOME);
        System.setProperty("os.name", "Linux");
        assertTrue("GitHub detection should be true", EnvUtilForTests.isGithubAction());
        assertTrue("OS detection should still report Linux", EnvUtilForTests.isLinux());
    }
}
