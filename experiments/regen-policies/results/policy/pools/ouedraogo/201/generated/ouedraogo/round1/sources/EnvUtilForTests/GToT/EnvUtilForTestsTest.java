package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EnvUtilForTestsTest {

    /** keys of the system properties that the tests manipulate */
    private static final String USER_HOME = "user.home";
    private static final String LOCAL_REPOSITORY = "localRepository";
    private static final String OS_NAME = "os.name";
    private static final String SLOW_JENKINS = CoreTestConstants.SLOW_JENKINS;

    /** backup of original values – restored after each test */
    private final Map<String, String> originalValues = new HashMap<>();

    /** -----------------------------------------------------------------
     *  Helper methods to save / restore system properties
     *  ----------------------------------------------------------------- */
    private void saveProperty(String key) {
        originalValues.put(key, System.getProperty(key));
    }

    private void restoreProperties() {
        for (Map.Entry<String, String> e : originalValues.entrySet()) {
            if (e.getValue() == null) {
                System.clearProperty(e.getKey());
            } else {
                System.setProperty(e.getKey(), e.getValue());
            }
        }
        originalValues.clear();
    }

    private void setProperty(String key, String value) {
        if (!originalValues.containsKey(key)) {
            saveProperty(key);
        }
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }

    @Before
    public void setUp() {
        // nothing – individual tests will call setProperty()
    }

    @After
    public void tearDown() {
        restoreProperties();
    }

    /** -----------------------------------------------------------------
     *  Tests for isGithubAction()
     *  ----------------------------------------------------------------- */

    @Test
    public void testIsGithubAction_userHomeMatches() {
        setProperty(USER_HOME, EnvUtilForTests.GITHUB_HOME);
        setProperty(LOCAL_REPOSITORY, null);
        assertTrue(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_localRepositoryMatches() {
        setProperty(USER_HOME, "/some/other/home");
        setProperty(LOCAL_REPOSITORY, EnvUtilForTests.GITHUB_HOME + "/repo");
        assertTrue(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_noMatch() {
        setProperty(USER_HOME, "/some/other/home");
        setProperty(LOCAL_REPOSITORY, "/another/prefix");
        assertFalse(EnvUtilForTests.isGithubAction());
    }

    /** -----------------------------------------------------------------
     *  Tests for operating‑system detection helpers
     *  ----------------------------------------------------------------- */

    @Test
    public void testIsWindows_true() {
        setProperty(OS_NAME, "Windows 10");
        assertTrue(EnvUtilForTests.isWindows());
    }

    @Test
    public void testIsWindows_false() {
        setProperty(OS_NAME, "Linux");
        assertFalse(EnvUtilForTests.isWindows());
    }

    @Test
    public void testIsMac_true() {
        setProperty(OS_NAME, "Mac OS X");
        assertTrue(EnvUtilForTests.isMac());
    }

    @Test
    public void testIsMac_false() {
        setProperty(OS_NAME, "Windows 10");
        assertFalse(EnvUtilForTests.isMac());
    }

    @Test
    public void testIsLinux_true() {
        setProperty(OS_NAME, "Linux");
        assertTrue(EnvUtilForTests.isLinux());
    }

    @Test
    public void testIsLinux_false() {
        setProperty(OS_NAME, "Mac OS X");
        assertFalse(EnvUtilForTests.isLinux());
    }

    /** -----------------------------------------------------------------
     *  Tests for isRunningOnSlowJenkins()
     *  ----------------------------------------------------------------- */

    @Test
    public void testIsRunningOnSlowJenkins_true() {
        setProperty(SLOW_JENKINS, "true");
        assertTrue(EnvUtilForTests.isRunningOnSlowJenkins());
    }

    @Test
    public void testIsRunningOnSlowJenkins_false() {
        setProperty(SLOW_JENKINS, null);
        assertFalse(EnvUtilForTests.isRunningOnSlowJenkins());
    }

    /** -----------------------------------------------------------------
     *  Tests for getLocalHostName()
     *  ----------------------------------------------------------------- */

    @Test
    public void testGetLocalHostName_returnsNonNullOrNull() {
        // The method may legitimately return null on some rare environments.
        // The test only asserts that it does not throw an exception.
        String hostName = EnvUtilForTests.getLocalHostName();
        // Accept both null and non‑null results.
        assertTrue(hostName == null || !hostName.isEmpty());
    }

    /** -----------------------------------------------------------------
     *  Tests for isLocalHostNameInList()
     *  ----------------------------------------------------------------- */

    @Test
    public void testIsLocalHostNameInList_matchIgnoreCase() {
        String realHost = EnvUtilForTests.getLocalHostName();
        assumeTrue(realHost != null); // skip if we cannot obtain a host name

        String[] list = new String[] { realHost.toUpperCase(), "someOtherHost" };
        assertTrue(EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test
    public void testIsLocalHostNameInList_noMatch() {
        String realHost = EnvUtilForTests.getLocalHostName();
        assumeTrue(realHost != null);

        String[] list = new String[] { "unknownHost1", "unknownHost2" };
        assertFalse(EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test(expected = NullPointerException.class)
    public void testIsLocalHostNameInList_nullArray() {
        // Passing a null array should result in NPE (the method iterates without null‑check)
        EnvUtilForTests.isLocalHostNameInList(null);
    }

    @Test
    public void testIsLocalHostNameInList_emptyArray() {
        assertFalse(EnvUtilForTests.isLocalHostNameInList(new String[0]));
    }

    /** -----------------------------------------------------------------
     *  Tests for getPathToBash()
     *  ----------------------------------------------------------------- */

    @Test
    public void testGetPathToBash_onLinux() {
        setProperty(OS_NAME, "Linux");
        assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX, EnvUtilForTests.getPathToBash());
    }

    @Test
    public void testGetPathToBash_notLinuxAndNotCygwin() {
        // Simulate a non‑Linux OS where the host name is **not** one of the Cygwin identifiers.
        setProperty(OS_NAME, "Windows 10");
        // We cannot reliably make the host name become "hetz" or "het", so we expect null.
        assertNull(EnvUtilForTests.getPathToBash());
    }

    /** -----------------------------------------------------------------
     *  Utility method to skip a test when the local host name cannot be resolved.
     *  ----------------------------------------------------------------- */
    private static void assumeTrue(boolean condition) {
        if (!condition) {
            org.junit.Assume.assumeTrue(condition);
        }
    }
}
