package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EnvUtilForTestsTest {

    // backup of the original system properties we are going to tamper with
    private Map<String, String> originalProperties = new HashMap<>();

    private static final String USER_HOME_KEY = "user.home";
    private static final String LOCAL_REPO_KEY = "localRepository";
    private static final String OS_NAME_KEY = "os.name";
    private static final String SLOW_JENKINS_KEY = CoreTestConstants.SLOW_JENKINS;

    @Before
    public void setUp() {
        backupProperty(USER_HOME_KEY);
        backupProperty(LOCAL_REPO_KEY);
        backupProperty(OS_NAME_KEY);
        backupProperty(SLOW_JENKINS_KEY);
    }

    @After
    public void tearDown() {
        restoreProperty(USER_HOME_KEY);
        restoreProperty(LOCAL_REPO_KEY);
        restoreProperty(OS_NAME_KEY);
        restoreProperty(SLOW_JENKINS_KEY);
    }

    private void backupProperty(String key) {
        originalProperties.put(key, System.getProperty(key));
    }

    private void restoreProperty(String key) {
        String value = originalProperties.get(key);
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }

    @Test
    public void testIsGithubAction_userHomeMatches() {
        System.setProperty(USER_HOME_KEY, EnvUtilForTests.GITHUB_HOME);
        System.clearProperty(LOCAL_REPO_KEY); // ensure it does not interfere
        assertTrue("Should detect GitHub Action when user.home matches", EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_localRepositoryStartsWithPrefix() {
        System.setProperty(USER_HOME_KEY, "/some/other/home");
        System.setProperty(LOCAL_REPO_KEY, EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/myRepo");
        assertTrue("Should detect GitHub Action when localRepository starts with prefix", EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testIsGithubAction_neitherCondition() {
        System.setProperty(USER_HOME_KEY, "/some/other/home");
        System.setProperty(LOCAL_REPO_KEY, "/some/other/repo");
        assertFalse("Should not detect GitHub Action when neither condition matches", EnvUtilForTests.isGithubAction());
    }

    @Test
    public void testOsDetection_windows() {
        System.setProperty(OS_NAME_KEY, "Windows 10");
        assertTrue("isWindows should be true for Windows OS name", EnvUtilForTests.isWindows());
        assertFalse("isMac should be false for Windows OS name", EnvUtilForTests.isMac());
        assertFalse("isLinux should be false for Windows OS name", EnvUtilForTests.isLinux());
    }

    @Test
    public void testOsDetection_mac() {
        System.setProperty(OS_NAME_KEY, "Mac OS X");
        assertTrue("isMac should be true for Mac OS name", EnvUtilForTests.isMac());
        assertFalse("isWindows should be false for Mac OS name", EnvUtilForTests.isWindows());
        assertFalse("isLinux should be false for Mac OS name", EnvUtilForTests.isLinux());
    }

    @Test
    public void testOsDetection_linux() {
        System.setProperty(OS_NAME_KEY, "Linux");
        assertTrue("isLinux should be true for Linux OS name", EnvUtilForTests.isLinux());
        assertFalse("isWindows should be false for Linux OS name", EnvUtilForTests.isWindows());
        assertFalse("isMac should be false for Linux OS name", EnvUtilForTests.isMac());
    }

    @Test
    public void testIsRunningOnSlowJenkins_present() {
        System.setProperty(SLOW_JENKINS_KEY, "true");
        assertTrue("Should detect slow Jenkins when property is set", EnvUtilForTests.isRunningOnSlowJenkins());
    }

    @Test
    public void testIsRunningOnSlowJenkins_absent() {
        System.clearProperty(SLOW_JENKINS_KEY);
        assertFalse("Should not detect slow Jenkins when property is absent", EnvUtilForTests.isRunningOnSlowJenkins());
    }

    @Test
    public void testGetLocalHostName_notNull() throws UnknownHostException {
        String expected = InetAddress.getLocalHost().getHostName();
        String actual = EnvUtilForTests.getLocalHostName();
        assertNotNull("Local host name should never be null", actual);
        assertEquals("Local host name should match InetAddress.getLocalHost()", expected, actual);
    }

    @Test
    public void testIsLocalHostNameInList_positive() {
        String localHost = EnvUtilForTests.getLocalHostName();
        assertNotNull("Pre‑condition: local host name must be non‑null", localHost);
        String[] list = new String[] { "someOtherHost", localHost, "anotherHost" };
        assertTrue("Should return true when local host name is present in the list (case‑insensitive)",
                EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test
    public void testIsLocalHostNameInList_negative() {
        String[] list = new String[] { "hostA", "hostB", "hostC" };
        assertFalse("Should return false when local host name is not present in the list",
                EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test
    public void testGetPathToBash_linux() {
        System.setProperty(OS_NAME_KEY, "Linux");
        String path = EnvUtilForTests.getPathToBash();
        assertEquals("On Linux the bash path should be CoreTestConstants.BASH_PATH_ON_LINUX",
                CoreTestConstants.BASH_PATH_ON_LINUX, path);
    }

    @Test
    public void testGetPathToBash_nonLinux_noMatchingHost() {
        // Force a non‑Linux OS name
        System.setProperty(OS_NAME_KEY, "Windows 10");
        // Most CI machines do not have a host name of "hetz" or "het".
        // Therefore the method should fall back to null.
        String path = EnvUtilForTests.getPathToBash();
        assertNull("When not Linux and host name not in {\"hetz\",\"het\"} the result should be null", path);
    }
}
