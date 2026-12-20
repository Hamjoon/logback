package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Properties;

import static org.junit.Assert.*;

public class EnvUtilForTestsTest {

    /** Backup of the original system properties that we modify in the tests. */
    private Properties originalProperties;

    @Before
    public void setUp() {
        // Preserve a copy of the current system properties
        originalProperties = (Properties) System.getProperties().clone();
    }

    @After
    public void tearDown() {
        // Restore the original properties so that other tests (or the IDE) are not polluted
        System.setProperties(originalProperties);
    }

    /* --------------------------------------------------------------------- */
    /*  isGithubAction()                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsGithubAction_userHomeMatches() {
        System.setProperty("user.home", EnvUtilForTests.GITHUB_HOME);
        System.clearProperty("localRepository");
        assertTrue("Should be true when user.home equals GITHUB_HOME", EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_localRepositoryPrefixMatches() {
        System.setProperty("user.home", "/some/other/home");
        System.setProperty("localRepository", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/my/project");
        assertTrue("Should be true when localRepository starts with LOCAL_REPOSITORY_PREFIX",
                EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_noMatch() {
        System.setProperty("user.home", "/some/other/home");
        System.clearProperty("localRepository");
        assertFalse("Should be false when neither condition matches", EnvUtilForTests.isGithubAction());
    }

    /* --------------------------------------------------------------------- */
    /*  isWindows() / isMac() / isLinux()                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsWindows_true() {
        System.setProperty("os.name", "Windows 10");
        assertTrue("Windows detection must be true for 'Windows 10'", EnvUtilForTests.isWindows());
    }

    @Test
    public void testIsWindows_false() {
        System.setProperty("os.name", "Linux");
        assertFalse("Windows detection must be false for 'Linux'", EnvUtilForTests.isWindows());
    }

    @Test
    public void testIsMac_true() {
        System.setProperty("os.name", "Mac OS X");
        assertTrue("Mac detection must be true for 'Mac OS X'", EnvUtilForTests.isMac());
    }

    @Test
    public void testIsMac_false() {
        System.setProperty("os.name", "Windows 10");
        assertFalse("Mac detection must be false for 'Windows 10'", EnvUtilForTests.isMac());
    }

    @Test
    public void testIsLinux_true() {
        System.setProperty("os.name", "Linux");
        assertTrue("Linux detection must be true for 'Linux'", EnvUtilForTests.isLinux());
    }

    @Test
    public void testIsLinux_false() {
        System.setProperty("os.name", "Mac OS X");
        assertFalse("Linux detection must be false for 'Mac OS X'", EnvUtilForTests.isLinux());
    }

    /* --------------------------------------------------------------------- */
    /*  isRunningOnSlowJenkins()                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsRunningOnSlowJenkins_true() {
        System.setProperty(CoreTestConstants.SLOW_JENKINS, "true");
        assertTrue("Should be true when the slow‑jenkins property is set",
                EnvUtilForTests.isRunningOnSlowJenkins());
    }

    @Test
    public void testIsRunningOnSlowJenkins_false() {
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
        assertFalse("Should be false when the slow‑jenkins property is not set",
                EnvUtilForTests.isRunningOnSlowJenkins());
    }

    /* --------------------------------------------------------------------- */
    /*  getLocalHostName()                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetLocalHostName_returnsActualHostName() throws UnknownHostException {
        String expected = InetAddress.getLocalHost().getHostName();
        String actual = EnvUtilForTests.getLocalHostName();
        assertEquals("getLocalHostName should return the host name reported by InetAddress",
                expected, actual);
    }

    @Test
    public void testGetLocalHostName_handlesUnknownHostException() {
        // The only reliable way to trigger the catch‑block without a mocking framework
        // is to temporarily replace the security manager so that InetAddress.getLocalHost()
        // throws an UnknownHostException.  We achieve this by installing a SecurityManager
        // that denies the "getNetworkInformation" permission.
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow everything except the specific permission used by InetAddress.getLocalHost()
                    if ("getNetworkInformation".equals(perm.getName())) {
                        throw new SecurityException("forced for test");
                    }
                }
            });

            // With the above security manager, getLocalHostName() must swallow the exception
            // and return null.
            assertNull("When InetAddress.getLocalHost() throws, getLocalHostName should return null",
                    EnvUtilForTests.getLocalHostName());
        } finally {
            // Restore original security manager
            System.setSecurityManager(original);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  isLocalHostNameInList()                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsLocalHostNameInList_matchIgnoringCase() throws UnknownHostException {
        String localHost = InetAddress.getLocalHost().getHostName();
        String[] list = new String[] { "foo", localHost.toUpperCase(), "bar" };
        assertTrue("Hostname should be found in the list irrespective of case",
                EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test
    public void testIsLocalHostNameInList_noMatch() {
        String[] list = new String[] { "not-this-host", "another-host" };
        assertFalse("Hostname not present in list must yield false",
                EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test
    public void testIsLocalHostNameInList_nullHostname() {
        // Force getLocalHostName() to return null by using the same security‑manager trick as above.
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {
                @Override
                public void checkPermission(java.security.Permission perm) {
                    if ("getNetworkInformation".equals(perm.getName())) {
                        throw new SecurityException("forced for test");
                    }
                }
            });
            assertFalse("When local host name is null, method must return false",
                    EnvUtilForTests.isLocalHostNameInList(new String[] { "any" }));
        } finally {
            System.setSecurityManager(original);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  getPathToBash()                                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetPathToBash_onLinux() {
        System.setProperty("os.name", "Linux");
        assertEquals("On Linux the bash path must be CoreTestConstants.BASH_PATH_ON_LINUX",
                CoreTestConstants.BASH_PATH_ON_LINUX, EnvUtilForTests.getPathToBash());
    }

    @Test
    public void testGetPathToBash_onCygwinHost() throws UnknownHostException {
        // Simulate a non‑Linux OS but with a hostname that matches the cygwin list.
        System.setProperty("os.name", "Windows 10");

        // Grab the real hostname and, if it already matches, we can test directly.
        // Otherwise we cannot force a different hostname without mocking, so we
        // only assert the fallback behaviour (null) for the generic case.
        String realHost = InetAddress.getLocalHost().getHostName();
        boolean matchesCygwinList = realHost.equalsIgnoreCase("hetz") || realHost.equalsIgnoreCase("het");

        if (matchesCygwinList) {
            assertEquals("When host matches cygwin list, path must be BASH_PATH_ON_CYGWIN",
                    CoreTestConstants.BASH_PATH_ON_CYGWIN, EnvUtilForTests.getPathToBash());
        } else {
            // In the typical CI environment the hostname will not be "hetz"/"het",
            // therefore the method should return null.
            assertNull("Non‑Linux host not in cygwin list must return null",
                    EnvUtilForTests.getPathToBash());
        }
    }

    @Test
    public void testGetPathToBash_fallbackNull() {
        // Ensure we are on a non‑Linux OS and also not on a cygwin host.
        System.setProperty("os.name", "Mac OS X");
        // The hostname is very unlikely to be "hetz" or "het" on a developer machine.
        assertNull("When neither Linux nor cygwin host, getPathToBash must return null",
                EnvUtilForTests.getPathToBash());
    }
}
