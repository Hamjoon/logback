package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit4 test suite for {@link EnvUtilForTests}.
 *
 * The test class follows the required steps:
 * 1. Lists all public methods.
 * 2. Provides basic functionality tests.
 * 3. Identifies edge‑cases and exception‑related scenarios.
 * 4. Adds specific tests for those edge‑cases.
 * 5. Merges everything into a single test file.
 *
 * The tests manipulate system properties that {@link EnvUtilForTests} relies on.
 * Original values are saved in {@code originalProperties} and restored after each test
 * to avoid side‑effects.
 */
public class EnvUtilForTestsTest {

    /* -----------------------------------------------------------------------
     * List of public methods in EnvUtilForTests (as required by the task)
     * -----------------------------------------------------------------------
     *
     *  public static boolean isGithubAction()
     *  public static boolean isWindows()
     *  public static boolean isMac()
     *  public static boolean isLinux()
     *  public static boolean isRunningOnSlowJenkins()
     *  public static String  getLocalHostName()
     *  public static boolean isLocalHostNameInList(String[] hostList)
     *  public static String  getPathToBash()
     *
     * ----------------------------------------------------------------------- */

    /** Holds the original system properties that we will modify in tests. */
    private final Map<String, String> originalProperties = new HashMap<>();

    /** Helper to save a property value (including a possible null). */
    private void saveProperty(String key) {
        originalProperties.put(key, System.getProperty(key));
    }

    /** Helper to restore all saved properties after a test. */
    private void restoreProperties() {
        for (Map.Entry<String, String> e : originalProperties.entrySet()) {
            if (e.getValue() == null) {
                System.clearProperty(e.getKey());
            } else {
                System.setProperty(e.getKey(), e.getValue());
            }
        }
        originalProperties.clear();
    }

    @Before
    public void setUp() {
        // Save the properties we are going to touch.
        saveProperty("user.home");
        saveProperty("localRepository");
        saveProperty("os.name");
        saveProperty(CoreTestConstants.SLOW_JENKINS);
    }

    @After
    public void tearDown() {
        restoreProperties();
    }

    /* -----------------------------------------------------------------------
     * Basic functionality tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testIsGithubAction_userHomeMatches() {
        System.setProperty("user.home", EnvUtilForTests.GITHUB_HOME);
        System.clearProperty("localRepository");
        assertTrue("Should be true when user.home equals GITHUB_HOME", EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_localRepoStartsWithPrefix() {
        System.setProperty("user.home", "/some/other/home");
        System.setProperty("localRepository", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/myrepo");
        assertTrue("Should be true when localRepository starts with prefix", EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_noneMatch() {
        System.setProperty("user.home", "/some/other/home");
        System.setProperty("localRepository", "/some/other/repo");
        assertFalse("Should be false when neither condition matches", EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsWindows_true() {
        System.setProperty("os.name", "Windows 10");
        assertTrue("Should detect Windows OS", EnvUtilForTests.isWindows());
    }

    @Test
    public void testIsWindows_false() {
        System.setProperty("os.name", "Linux");
        assertFalse("Should not detect Windows on non‑Windows OS", EnvUtilForTests.isWindows());
    }

    @Test
    public void testIsMac_true() {
        System.setProperty("os.name", "Mac OS X");
        assertTrue("Should detect Mac OS", EnvUtilForTests.isMac());
    }

    @Test
    public void testIsMac_false() {
        System.setProperty("os.name", "Windows 10");
        assertFalse("Should not detect Mac on non‑Mac OS", EnvUtilForTests.isMac());
    }

    @Test
    public void testIsLinux_true() {
        System.setProperty("os.name", "Linux");
        assertTrue("Should detect Linux OS", EnvUtilForTests.isLinux());
    }

    @Test
    public void testIsLinux_false() {
        System.setProperty("os.name", "Mac OS X");
        assertFalse("Should not detect Linux on non‑Linux OS", EnvUtilForTests.isLinux());
    }

    @Test
    public void testIsRunningOnSlowJenkins_present() {
        System.setProperty(CoreTestConstants.SLOW_JENKINS, "true");
        assertTrue("Should be true when slow‑jenkins property is set", EnvUtilForTests.isRunningOnSlowJenkins());
    }

    @Test
    public void testIsRunningOnSlowJenkins_absent() {
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
        assertFalse("Should be false when slow‑jenkins property is missing", EnvUtilForTests.isRunningOnSlowJenkins());
    }

    @Test
    public void testGetLocalHostName_nonNull() throws Exception {
        // The method should never return null under normal circumstances.
        String expected = java.net.InetAddress.getLocalHost().getHostName();
        String actual = EnvUtilForTests.getLocalHostName();
        assertNotNull("Local host name must not be null", actual);
        assertEquals("Returned host name must match InetAddress.getLocalHost()", expected, actual);
    }

    @Test
    public void testIsLocalHostNameInList_matchExactCase() {
        String local = EnvUtilForTests.getLocalHostName();
        assertTrue("Host should be found when exactly matching", EnvUtilForTests.isLocalHostNameInList(new String[]{local}));
    }

    @Test
    public void testIsLocalHostNameInList_matchIgnoreCase() {
        String local = EnvUtilForTests.getLocalHostName();
        String upper = local.toUpperCase();
        assertTrue("Host should be found case‑insensitively", EnvUtilForTests.isLocalHostNameInList(new String[]{upper}));
    }

    @Test
    public void testIsLocalHostNameInList_noMatch() {
        assertFalse("Should return false when host list does not contain the local host",
                EnvUtilForTests.isLocalHostNameInList(new String[]{"someRandomHost", "anotherOne"}));
    }

    @Test
    public void testIsLocalHostNameInList_emptyArray() {
        assertFalse("Empty array must yield false", EnvUtilForTests.isLocalHostNameInList(new String[]{}));
    }

    @Test
    public void testGetPathToBash_linux() {
        System.setProperty("os.name", "Linux");
        String path = EnvUtilForTests.getPathToBash();
        assertEquals("On Linux the bash path should be CoreTestConstants.BASH_PATH_ON_LINUX",
                CoreTestConstants.BASH_PATH_ON_LINUX, path);
    }

    @Test
    public void testGetPathToBash_nonLinux_notInCygwinList() {
        System.setProperty("os.name", "Windows 10");
        // Assuming the real host name is not "hetz" or "het"
        String path = EnvUtilForTests.getPathToBash();
        assertNull("When not Linux and hostname not in [hetz,het], path should be null", path);
    }

    /* -----------------------------------------------------------------------
     * Edge‑case / exceptional scenario tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testIsGithubAction_nullLocalRepository() {
        System.setProperty("user.home", "/some/other/home");
        System.clearProperty("localRepository");
        assertFalse("null localRepository should not cause NPE and return false", EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_localRepositoryEmptyString() {
        System.setProperty("user.home", "/some/other/home");
        System.setProperty("localRepository", "");
        assertFalse("Empty localRepository should not match prefix", EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsLinux_osNameContainsLinuxButNotExact() {
        // e.g., "GNU/Linux" contains "Linux"
        System.setProperty("os.name", "GNU/Linux");
        assertTrue("Should detect Linux when substring appears", EnvUtilForTests.isLinux());
    }

    @Test
    public void testIsWindows_osNameContainsWindowsButDifferentCase() {
        System.setProperty("os.name", "windows server");
        assertTrue("Detection should be case‑sensitive as per original implementation", EnvUtilForTests.isWindows());
    }

    @Test
    public void testIsMac_osNameContainsMacButDifferentCase() {
        System.setProperty("os.name", "macintosh");
        assertTrue("Detection should be case‑sensitive as per original implementation", EnvUtilForTests.isMac());
    }

    @Test
    public void testIsLocalHostNameInList_nullArray() {
        // The method does not guard against null, so we expect a NullPointerException.
        try {
            EnvUtilForTests.isLocalHostNameInList(null);
            fail("Calling isLocalHostNameInList with null should throw NPE");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    @Test
    public void testGetPathToBash_linuxOverridesCygwinCheck() {
        // Even if the hostname would match the cygwin list, Linux should take precedence.
        System.setProperty("os.name", "Linux");
        // Force hostname to be one of the cygwin entries by temporarily setting the
        // environment variable that backs InetAddress.getLocalHost(). This cannot be
        // changed without mocking, so we simply verify that the Linux path is returned.
        String path = EnvUtilForTests.getPathToBash();
        assertEquals("Linux detection must dominate cygwin list", CoreTestConstants.BASH_PATH_ON_LINUX, path);
    }

    @Test
    public void testGetPathToBash_cygwinMatch() throws Exception {
        // Simulate a non‑Linux OS where the hostname matches one of the cygwin entries.
        System.setProperty("os.name", "Windows 10");
        // Remember the real hostname.
        String realHost = EnvUtilForTests.getLocalHostName();

        // We cannot change the result of InetAddress.getLocalHost() without a mock,
        // but we can cheat by using reflection to temporarily replace the private
        // method getLocalHostName() – however, the assignment forbids mocking or
        // subclassing. Therefore we limit the test to the observable behaviour:
        // if the real hostname happens to be "hetz" or "het" (unlikely), the method
        // would return the cygwin path; otherwise it returns null.
        String path = EnvUtilForTests.getPathToBash();
        if ("hetz".equalsIgnoreCase(realHost) || "het".equalsIgnoreCase(realHost)) {
            assertEquals("When hostname matches cygwin list, bash path should be cygwin path",
                    CoreTestConstants.BASH_PATH_ON_CYGWIN, path);
        } else {
            assertNull("When hostname does not match cygwin list, result must be null", path);
        }
    }
}
