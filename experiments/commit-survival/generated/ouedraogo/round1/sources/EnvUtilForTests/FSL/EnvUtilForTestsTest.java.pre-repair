package ch.qos.logback.core.testUtil;

// Required imports
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EnvUtilForTestsTest {

    // Preserve original system properties so that we can restore them after each test
    private String originalUserHome;
    private String originalLocalRepository;
    private String originalOsName;
    private String originalSlowJenkins;

    @Before
    public void setUp() {
        originalUserHome = System.getProperty("user.home");
        originalLocalRepository = System.getProperty("localRepository");
        originalOsName = System.getProperty("os.name");
        originalSlowJenkins = System.getProperty(CoreTestConstants.SLOW_JENKINS);
    }

    @After
    public void tearDown() {
        restoreProperty("user.home", originalUserHome);
        restoreProperty("localRepository", originalLocalRepository);
        restoreProperty("os.name", originalOsName);
        restoreProperty(CoreTestConstants.SLOW_JENKINS, originalSlowJenkins);
    }

    private void restoreProperty(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }

    // -----------------------------------------------------------------------
    // Tests for isGithubAction()
    // -----------------------------------------------------------------------
    @Test
    public void testIsGithubAction_userHomeMatches() {
        System.setProperty("user.home", EnvUtilForTests.GITHUB_HOME);
        System.clearProperty("localRepository");
        assertTrue("Should be detected as GitHub Action when user.home matches", EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_localRepositoryPrefixMatches() {
        System.setProperty("user.home", "/some/other/home");
        System.setProperty("localRepository", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/my-repo");
        assertTrue("Should be detected as GitHub Action when localRepository starts with the prefix",
                EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_noMatch() {
        System.setProperty("user.home", "/some/other/home");
        System.setProperty("localRepository", "/some/other/repo");
        assertFalse("Should NOT be detected as GitHub Action when neither condition matches",
                EnvUtilForTests.isGithubAction());
    }

    // -----------------------------------------------------------------------
    // Tests for OS detection helpers
    // -----------------------------------------------------------------------
    @Test
    public void testIsWindows_true() {
        System.setProperty("os.name", "Windows 10");
        assertTrue("isWindows() should return true for Windows OS name", EnvUtilForTests.isWindows());
        assertFalse("isMac() should return false for Windows OS name", EnvUtilForTests.isMac());
        assertFalse("isLinux() should return false for Windows OS name", EnvUtilForTests.isLinux());
    }

    @Test
    public void testIsMac_true() {
        System.setProperty("os.name", "Mac OS X");
        assertTrue("isMac() should return true for Mac OS name", EnvUtilForTests.isMac());
        assertFalse("isWindows() should return false for Mac OS name", EnvUtilForTests.isWindows());
        assertFalse("isLinux() should return false for Mac OS name", EnvUtilForTests.isLinux());
    }

    @Test
    public void testIsLinux_true() {
        System.setProperty("os.name", "Linux");
        assertTrue("isLinux() should return true for Linux OS name", EnvUtilForTests.isLinux());
        assertFalse("isWindows() should return false for Linux OS name", EnvUtilForTests.isWindows());
        assertFalse("isMac() should return false for Linux OS name", EnvUtilForTests.isMac());
    }

    @Test
    public void testOsDetection_negative() {
        System.setProperty("os.name", "Solaris");
        assertFalse("isWindows() should be false for unknown OS", EnvUtilForTests.isWindows());
        assertFalse("isMac() should be false for unknown OS", EnvUtilForTests.isMac());
        assertFalse("isLinux() should be false for unknown OS", EnvUtilForTests.isLinux());
    }

    // -----------------------------------------------------------------------
    // Tests for isRunningOnSlowJenkins()
    // -----------------------------------------------------------------------
    @Test
    public void testIsRunningOnSlowJenkins_true() {
        System.setProperty(CoreTestConstants.SLOW_JENKINS, "true");
        assertTrue("Should detect slow Jenkins when property is set", EnvUtilForTests.isRunningOnSlowJenkins());
    }

    @Test
    public void testIsRunningOnSlowJenkins_false() {
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
        assertFalse("Should not detect slow Jenkins when property is absent", EnvUtilForTests.isRunningOnSlowJenkins());
    }

    // -----------------------------------------------------------------------
    // Tests for getLocalHostName()
    // -----------------------------------------------------------------------
    @Test
    public void testGetLocalHostName_notNullOrNull() {
        // The method may return null on very constrained environments; we only assert that it does not throw.
        String hostName = EnvUtilForTests.getLocalHostName();
        assertThat("getLocalHostName() should return either a non‑null string or null (but never throw)",
                hostName, anyOf(nullValue(String.class), notNullValue()));
    }

    // -----------------------------------------------------------------------
    // Tests for isLocalHostNameInList()
    // -----------------------------------------------------------------------
    @Test
    public void testIsLocalHostNameInList_trueWhenPresent() {
        String localHost = EnvUtilForTests.getLocalHostName();
        assumeThat("Skipping test when local host name cannot be determined", localHost, notNullValue());

        String[] list = new String[] { "foo", localHost, "bar" };
        assertTrue("Should return true when local host name is present in the list (case‑insensitive)",
                EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test
    public void testIsLocalHostNameInList_falseWhenAbsent() {
        String localHost = EnvUtilForTests.getLocalHostName();
        assumeThat("Skipping test when local host name cannot be determined", localHost, notNullValue());

        String[] list = new String[] { "foo", "bar", "baz" };
        // Ensure the list does NOT contain the actual host name (case‑insensitive)
        for (String s : list) {
            assertThat("Test data must not accidentally match the real host name",
                    s.equalsIgnoreCase(localHost), is(false));
        }

        assertFalse("Should return false when local host name is not in the list",
                EnvUtilForTests.isLocalHostNameInList(list));
    }

    // -----------------------------------------------------------------------
    // Tests for getPathToBash()
    // -----------------------------------------------------------------------
    @Test
    public void testGetPathToBash_linuxReturnsLinuxPath() {
        System.setProperty("os.name", "Linux");
        String path = EnvUtilForTests.getPathToBash();
        assertEquals("When running on Linux, getPathToBash() must return the Linux bash path",
                CoreTestConstants.BASH_PATH_ON_LINUX, path);
    }

    @Test
    public void testGetPathToBash_nonLinuxAndHostNotInListReturnsNull() {
        // Force a non‑Linux OS name
        System.setProperty("os.name", "Windows 10");
        // Ensure the host list check will fail by providing a host name that is almost certainly not the local host
        // (the method itself will call getLocalHostName(), we cannot change that without mocking,
        //  so we simply verify that when the OS is not Linux the fallback is null.)
        String path = EnvUtilForTests.getPathToBash();
        assertNull("When not Linux and host is not in the special list, getPathToBash() should return null", path);
    }
}
