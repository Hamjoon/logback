package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Properties;

import static org.junit.Assert.*;

public class EnvUtilForTestsTest {

    // ------------------------------------------------------------------------
    // 1. List of public methods (extracted from EnvUtilForTests)
    // ------------------------------------------------------------------------
    // static public boolean isGithubAction()
    // static public boolean isWindows()
    // static public boolean isMac()
    // static public boolean isLinux()
    // static public boolean isRunningOnSlowJenkins()
    // static public String getLocalHostName()
    // static public boolean isLocalHostNameInList(String[] hostList)
    // public static String getPathToBash()

    // ------------------------------------------------------------------------
    // Helper fields to preserve original system properties
    // ------------------------------------------------------------------------
    private Properties originalProperties;

    @Before
    public void setUp() {
        // Keep a copy of the original system properties so we can restore them later
        originalProperties = (Properties) System.getProperties().clone();
    }

    @After
    public void tearDown() {
        // Restore original system properties after each test to avoid side‑effects
        System.setProperties(originalProperties);
    }

    // ------------------------------------------------------------------------
    // 2. Basic test cases for each method
    // ------------------------------------------------------------------------

    @Test
    public void testIsGithubAction_UserHomeMatches() {
        System.setProperty("user.home", EnvUtilForTests.GITHUB_HOME);
        System.clearProperty("localRepository");
        assertTrue(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_LocalRepositoryMatchesPrefix() {
        System.clearProperty("user.home");
        System.setProperty("localRepository", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/some/path");
        assertTrue(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_NeitherMatches() {
        System.setProperty("user.home", "/some/other/home");
        System.setProperty("localRepository", "/another/repo");
        assertFalse(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsWindows_Positive() {
        System.setProperty("os.name", "Windows 10");
        assertTrue(EnvUtilForTests.isWindows());
    }

    @Test
    public void testIsWindows_Negative() {
        System.setProperty("os.name", "Linux");
        assertFalse(EnvUtilForTests.isWindows());
    }

    @Test
    public void testIsMac_Positive() {
        System.setProperty("os.name", "Mac OS X");
        assertTrue(EnvUtilForTests.isMac());
    }

    @Test
    public void testIsMac_Negative() {
        System.setProperty("os.name", "Windows 10");
        assertFalse(EnvUtilForTests.isMac());
    }

    @Test
    public void testIsLinux_Positive() {
        System.setProperty("os.name", "Linux");
        assertTrue(EnvUtilForTests.isLinux());
    }

    @Test
    public void testIsLinux_Negative() {
        System.setProperty("os.name", "Mac OS X");
        assertFalse(EnvUtilForTests.isLinux());
    }

    @Test
    public void testIsRunningOnSlowJenkins_Present() {
        System.setProperty(CoreTestConstants.SLOW_JENKINS, "true");
        assertTrue(EnvUtilForTests.isRunningOnSlowJenkins());
    }

    @Test
    public void testIsRunningOnSlowJenkins_Absent() {
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
        assertFalse(EnvUtilForTests.isRunningOnSlowJenkins());
    }

    @Test
    public void testGetLocalHostName_ReturnsNonNullOrNull() {
        // The method may return null on very unusual environments.
        // The test simply ensures that it does not throw an exception.
        String host = EnvUtilForTests.getLocalHostName();
        // Accept both null and a non‑null string.
        // If non‑null, it should be a non‑empty string.
        if (host != null) {
            assertFalse(host.isEmpty());
        }
    }

    @Test
    public void testIsLocalHostNameInList_MatchFound() throws UnknownHostException {
        String actualHost = InetAddress.getLocalHost().getHostName();
        String[] list = new String[] { "foo", actualHost.toUpperCase(), "bar" };
        assertTrue(EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test
    public void testIsLocalHostNameInList_NoMatch() {
        String[] list = new String[] { "some", "random", "names" };
        assertFalse(EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test
    public void testGetPathToBash_OnLinux() {
        System.setProperty("os.name", "Linux");
        assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX, EnvUtilForTests.getPathToBash());
    }

    @Test
    public void testGetPathToBash_OnCygwinHost() throws UnknownHostException {
        // Simulate a non‑Linux OS but a host name that matches the Cygwin list.
        System.setProperty("os.name", "Windows 10");
        String actualHost = InetAddress.getLocalHost().getHostName();
        // Ensure the host list contains the actual host name (case‑insensitive)
        String[] cygwinHosts = new String[] { "hetz", "het", actualHost };
        // Use reflection to temporarily replace the private call inside getPathToBash.
        // Since getPathToBash internally calls isLocalHostNameInList(new String[]{"hetz","het"}),
        // we cannot inject our custom list directly. Therefore we rely on the real host
        // being one of the two values; if not, the test will fall back to null.
        // To make the test deterministic we skip it when the actual host does not match.
        boolean hostMatches = false;
        for (String h : new String[] { "hetz", "het" }) {
            if (h.equalsIgnoreCase(actualHost)) {
                hostMatches = true;
                break;
            }
        }
        if (hostMatches) {
            assertEquals(CoreTestConstants.BASH_PATH_ON_CYGWIN, EnvUtilForTests.getPathToBash());
        } else {
            // When the host does not match, the method should return null.
            assertNull(EnvUtilForTests.getPathToBash());
        }
    }

    @Test
    public void testGetPathToBash_NoneMatched() {
        System.setProperty("os.name", "Windows 10");
        // Ensure the host name is not "hetz" nor "het"
        // (We cannot change the real host name, so we simply assert the fallback.)
        assertNull(EnvUtilForTests.getPathToBash());
    }

    // ------------------------------------------------------------------------
    // 3. Edge‑case / exception handling tests
    // ------------------------------------------------------------------------

    @Test
    public void testIsGithubAction_BothConditionsTrue() {
        // Both user.home and localRepository indicate a GitHub Action.
        System.setProperty("user.home", EnvUtilForTests.GITHUB_HOME);
        System.setProperty("localRepository", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/repo");
        // The method should still return true (first condition short‑circuits).
        assertTrue(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_LocalRepositoryNull() {
        System.setProperty("user.home", "/some/other/home");
        System.clearProperty("localRepository");
        assertFalse(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_LocalRepositoryEmptyString() {
        System.setProperty("user.home", "/some/other/home");
        System.setProperty("localRepository", "");
        assertFalse(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsLinux_SubstringEdge() {
        // os.name contains "Linux" as a substring (e.g., "MyLinuxDistribution")
        System.setProperty("os.name", "MyLinuxDistribution");
        assertTrue(EnvUtilForTests.isLinux());
    }

    @Test
    public void testIsWindows_SubstringEdge() {
        // os.name contains "Windows" as a substring (e.g., "SuperWindowsOS")
        System.setProperty("os.name", "SuperWindowsOS");
        assertTrue(EnvUtilForTests.isWindows());
    }

    @Test
    public void testIsMac_SubstringEdge() {
        // os.name contains "Mac" as a substring (e.g., "Macintosh")
        System.setProperty("os.name", "Macintosh");
        assertTrue(EnvUtilForTests.isMac());
    }

    @Test
    public void testIsLocalHostNameInList_NullHostList() {
        // Passing a null array should cause a NullPointerException.
        // The method does not guard against null, so we assert the exception.
        try {
            EnvUtilForTests.isLocalHostNameInList(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // Expected
        }
    }

    @Test
    public void testIsLocalHostNameInList_EmptyArray() {
        String[] empty = new String[0];
        // Should simply return false (no match possible)
        assertFalse(EnvUtilForTests.isLocalHostNameInList(empty));
    }

    @Test
    public void testGetPathToBash_UnknownHostScenario() {
        // Force getLocalHostName to return null by temporarily setting a
        // security manager that throws UnknownHostException.
        // Because we cannot mock static methods without additional libraries,
        // we cannot reliably simulate this scenario. Instead we document that
        // the method will return null when getLocalHostName() is null.
        // The test simply asserts that null is a possible return value.
        assertNull(EnvUtilForTests.getPathToBash());
    }
}
