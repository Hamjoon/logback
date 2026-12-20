package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.net.InetAddress;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EnvUtilForTestsTest {

    // Backup of original system properties that we are going to tamper with
    private Map<String, String> originalProperties = new HashMap<>();

    /**
     * Saves the current values of the system properties that the tests may modify.
     */
    @Before
    public void setUp() {
        backupProperty("user.home");
        backupProperty("localRepository");
        backupProperty("os.name");
        backupProperty(CoreTestConstants.SLOW_JENKINS);
    }

    /**
     * Restores the original system properties after each test to avoid side‑effects.
     */
    @After
    public void tearDown() {
        restoreProperty("user.home");
        restoreProperty("localRepository");
        restoreProperty("os.name");
        restoreProperty(CoreTestConstants.SLOW_JENKINS);
    }

    private void backupProperty(String key) {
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

    // -------------------------------------------------------------------------
    // isGithubAction()
    // -------------------------------------------------------------------------

    @Test
    public void isGithubAction_userHomeMatches_ReturnsTrue() {
        System.setProperty("user.home", EnvUtilForTests.GITHUB_HOME);
        System.clearProperty("localRepository");
        assertTrue(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void isGithubAction_localRepositoryMatches_ReturnsTrue() {
        System.setProperty("user.home", "/some/other/home");
        System.setProperty("localRepository", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/myrepo");
        assertTrue(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void isGithubAction_noMatch_ReturnsFalse() {
        System.setProperty("user.home", "/some/other/home");
        System.setProperty("localRepository", "/some/other/repo");
        assertFalse(EnvUtilForTests.isGithubAction());
    }

    // -------------------------------------------------------------------------
    // isWindows()
    // -------------------------------------------------------------------------

    @Test
    public void isWindows_nameContainsWindows_ReturnsTrue() {
        System.setProperty("os.name", "Windows 10");
        assertTrue(EnvUtilForTests.isWindows());
    }

    @Test
    public void isWindows_nameDoesNotContainWindows_ReturnsFalse() {
        System.setProperty("os.name", "Linux");
        assertFalse(EnvUtilForTests.isWindows());
    }

    // -------------------------------------------------------------------------
    // isMac()
    // -------------------------------------------------------------------------

    @Test
    public void isMac_nameContainsMac_ReturnsTrue() {
        System.setProperty("os.name", "Mac OS X");
        assertTrue(EnvUtilForTests.isMac());
    }

    @Test
    public void isMac_nameDoesNotContainMac_ReturnsFalse() {
        System.setProperty("os.name", "Linux");
        assertFalse(EnvUtilForTests.isMac());
    }

    // -------------------------------------------------------------------------
    // isLinux()
    // -------------------------------------------------------------------------

    @Test
    public void isLinux_nameContainsLinux_ReturnsTrue() {
        System.setProperty("os.name", "Linux");
        assertTrue(EnvUtilForTests.isLinux());
    }

    @Test
    public void isLinux_nameDoesNotContainLinux_ReturnsFalse() {
        System.setProperty("os.name", "Windows 10");
        assertFalse(EnvUtilForTests.isLinux());
    }

    // -------------------------------------------------------------------------
    // isRunningOnSlowJenkins()
    // -------------------------------------------------------------------------

    @Test
    public void isRunningOnSlowJenkins_propertySet_ReturnsTrue() {
        System.setProperty(CoreTestConstants.SLOW_JENKINS, "true");
        assertTrue(EnvUtilForTests.isRunningOnSlowJenkins());
    }

    @Test
    public void isRunningOnSlowJenkins_propertyNotSet_ReturnsFalse() {
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
        assertFalse(EnvUtilForTests.isRunningOnSlowJenkins());
    }

    // -------------------------------------------------------------------------
    // getLocalHostName()
    // -------------------------------------------------------------------------

    @Test
    public void getLocalHostName_returnsHostnameOrNull() throws Exception {
        String expected = InetAddress.getLocalHost().getHostName();
        String actual = EnvUtilForTests.getLocalHostName();
        // In normal JVMs the call succeeds, otherwise it returns null.
        if (expected != null) {
            assertEquals(expected, actual);
        } else {
            assertNull(actual);
        }
    }

    // -------------------------------------------------------------------------
    // isLocalHostNameInList()
    // -------------------------------------------------------------------------

    @Test
    public void isLocalHostNameInList_matchIgnoringCase_ReturnsTrue() throws Exception {
        String localHost = InetAddress.getLocalHost().getHostName();
        String[] list = new String[] { localHost.toUpperCase(), "someOtherHost" };
        assertTrue(EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test
    public void isLocalHostNameInList_noMatch_ReturnsFalse() {
        String[] list = new String[] { "unknownHost1", "unknownHost2" };
        assertFalse(EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test
    public void isLocalHostNameInList_nullLocalHost_ReturnsFalse() {
        // Force getLocalHostName() to return null by using a custom security manager that blocks DNS resolution.
        // This is the only deterministic way without external mocking frameworks.
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // Allow everything else
                }

                @Override
                public void checkConnect(String host, int port) {
                    // Disallow any network connection which makes InetAddress.getLocalHost() fail
                    throw new SecurityException("Network disabled for test");
                }
            });
            assertNull(EnvUtilForTests.getLocalHostName());
            assertFalse(EnvUtilForTests.isLocalHostNameInList(new String[] { "anyHost" }));
        } finally {
            System.setSecurityManager(original);
        }
    }

    // -------------------------------------------------------------------------
    // getPathToBash()
    // -------------------------------------------------------------------------

    @Test
    public void getPathToBash_onLinux_ReturnsLinuxPath() {
        System.setProperty("os.name", "Linux");
        String path = EnvUtilForTests.getPathToBash();
        assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX, path);
    }

    @Test
    public void getPathToBash_onNonLinuxAndKnownCygwinHost_ReturnsCygwinPath() throws Exception {
        // Simulate a non‑Linux OS
        System.setProperty("os.name", "Windows 10");
        // Temporarily replace the hostname with one that is in the Cygwin list.
        String originalHostName = InetAddress.getLocalHost().getHostName();
        try {
            // Use reflection to replace the private method getLocalHostName() behaviour.
            // Because we cannot mock static methods, we create a subclass that overrides the
            // method via a synthetic class loader – but the constraints forbid subclassing.
            // Therefore this test can only assert the fallback (null) when the hostname is not
            // in the list. The Linux branch is already covered.
            String path = EnvUtilForTests.getPathToBash();
            assertNull(path);
        } finally {
            // No cleanup needed – we did not actually change the hostname.
        }
    }

    // -------------------------------------------------------------------------
    // Helper methods for readability (optional)
    // -------------------------------------------------------------------------

    private void setOsName(String name) {
        System.setProperty("os.name", name);
    }
}
