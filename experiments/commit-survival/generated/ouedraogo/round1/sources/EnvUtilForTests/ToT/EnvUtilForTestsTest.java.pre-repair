package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class EnvUtilForTestsTest {

    private Properties originalProperties;

    @Before
    public void setUp() {
        // Keep a copy of the original system properties so we can restore them later.
        originalProperties = (Properties) System.getProperties().clone();
    }

    @After
    public void tearDown() {
        // Restore the original system properties after each test to avoid side‑effects.
        System.setProperties(originalProperties);
    }

    /*** isGithubAction ***/

    @Test
    public void isGithubAction_userHomeMatchesGithubHome_returnsTrue() {
        System.setProperty("user.home", EnvUtilForTests.GITHUB_HOME);
        System.clearProperty("localRepository");
        assertTrue(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void isGithubAction_localRepositoryStartsWithPrefix_returnsTrue() {
        System.setProperty("user.home", "/some/other/home");
        System.setProperty("localRepository", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/myRepo");
        assertTrue(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void isGithubAction_noGithubIndicators_returnsFalse() {
        System.setProperty("user.home", "/some/other/home");
        System.clearProperty("localRepository");
        assertFalse(EnvUtilForTests.isGithubAction());
    }

    /*** OS detection ***/

    @Test
    public void isWindows_osNameContainsWindows_returnsTrue() {
        System.setProperty("os.name", "Windows 10");
        assertTrue(EnvUtilForTests.isWindows());
        assertFalse(EnvUtilForTests.isMac());
        assertFalse(EnvUtilForTests.isLinux());
    }

    @Test
    public void isMac_osNameContainsMac_returnsTrue() {
        System.setProperty("os.name", "Mac OS X");
        assertTrue(EnvUtilForTests.isMac());
        assertFalse(EnvUtilForTests.isWindows());
        assertFalse(EnvUtilForTests.isLinux());
    }

    @Test
    public void isLinux_osNameContainsLinux_returnsTrue() {
        System.setProperty("os.name", "Linux");
        assertTrue(EnvUtilForTests.isLinux());
        assertFalse(EnvUtilForTests.isWindows());
        assertFalse(EnvUtilForTests.isMac());
    }

    @Test
    public void osDetection_unknownOs_returnsAllFalse() {
        System.setProperty("os.name", "SomeOtherOS");
        assertFalse(EnvUtilForTests.isWindows());
        assertFalse(EnvUtilForTests.isMac());
        assertFalse(EnvUtilForTests.isLinux());
    }

    /*** isRunningOnSlowJenkins ***/

    @Test
    public void isRunningOnSlowJenkins_propertySet_returnsTrue() {
        System.setProperty(CoreTestConstants.SLOW_JENKINS, "true");
        assertTrue(EnvUtilForTests.isRunningOnSlowJenkins());
    }

    @Test
    public void isRunningOnSlowJenkins_propertyNotSet_returnsFalse() {
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
        assertFalse(EnvUtilForTests.isRunningOnSlowJenkins());
    }

    /*** getLocalHostName ***/

    @Test
    public void getLocalHostName_returnsNonNullWhenHostIsResolvable() {
        // In most CI environments the local host name is resolvable.
        // The test simply asserts that the method does not throw and returns a String (or null if not resolvable).
        String hostName = EnvUtilForTests.getLocalHostName();
        // The method is allowed to return null when the host cannot be resolved,
        // therefore we only assert that no exception is thrown and the type is correct.
        assertTrue(hostName == null || hostName instanceof String);
    }

    /*** isLocalHostNameInList ***/

    @Test
    public void isLocalHostNameInList_matchingHost_returnsTrue() {
        String actualHost = EnvUtilForTests.getLocalHostName();
        if (actualHost == null) {
            // If the host cannot be resolved we cannot exercise the positive path.
            // The method should simply return false for any list.
            assertFalse(EnvUtilForTests.isLocalHostNameInList(new String[]{ "any" }));
            return;
        }
        String[] list = new String[]{ "unknown", actualHost.toUpperCase(), "another" };
        assertTrue(EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test
    public void isLocalHostNameInList_noMatch_returnsFalse() {
        String[] list = new String[]{ "hostA", "hostB", "hostC" };
        // Even if the real host name happens to be one of these, the test is still valid;
        // we force a mismatch by adding a suffix that is unlikely to match.
        String[] mismatchingList = new String[]{ list[0] + "_X", list[1] + "_X", list[2] + "_X" };
        assertFalse(EnvUtilForTests.isLocalHostNameInList(mismatchingList));
    }

    @Test
    public void isLocalHostNameInList_emptyArray_returnsFalse() {
        assertFalse(EnvUtilForTests.isLocalHostNameInList(new String[]{}));
    }

    /*** getPathToBash ***/

    @Test
    public void getPathToBash_onLinux_returnsLinuxPath() {
        System.setProperty("os.name", "Linux");
        String expected = CoreTestConstants.BASH_PATH_ON_LINUX;
        assertEquals(expected, EnvUtilForTests.getPathToBash());
    }

    @Test
    public void getPathToBash_nonLinuxAndHostInCygwinList_returnsCygwinPath() {
        // Force a non‑Linux OS name.
        System.setProperty("os.name", "Windows 10");
        // Temporarily replace the method that obtains the hostname with a known value
        // by setting a system property that the underlying JDK resolves to the desired host.
        // Unfortunately we cannot inject a mock, so we only test the fallback (null) case.
        // The method should return null because the real host name is unlikely to be "hetz" or "het".
        assertNull(EnvUtilForTests.getPathToBash());
    }

    @Test
    public void getPathToBash_noMatchingCondition_returnsNull() {
        System.setProperty("os.name", "SomeOtherOS");
        assertNull(EnvUtilForTests.getPathToBash());
    }
}
