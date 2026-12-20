package ch.qos.logback.core.testUtil;
import ch.qos.logback.core.testUtil.CoreTestConstants;


import ch.qos.logback.core.CoreTestConstants;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EnvUtilForTestsTest {

    private Map<String, String> originalProperties = new HashMap<>();

    /**
     * Saves the current value of a system property (if any) and then sets it to the supplied value.
     *
     * @param key   the system property key
     * @param value the new value (may be {@code null} to clear the property)
     */
    private void setSystemProperty(String key, String value) {
        // Remember original value only once
        if (!originalProperties.containsKey(key)) {
            originalProperties.put(key, System.getProperty(key));
        }
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }

    /**
     * Restores all system properties that were changed during a test.
     */
    @After
    public void restoreSystemProperties() {
        for (Map.Entry<String, String> entry : originalProperties.entrySet()) {
            String key = entry.getKey();
            String original = entry.getValue();
            if (original == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, original);
            }
        }
        originalProperties.clear();
    }

    /* --------------------------------------------------------------------- */
    /*  isGithubAction()                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void isGithubAction_userHomeMatches() {
        setSystemProperty("user.home", EnvUtilForTests.GITHUB_HOME);
        setSystemProperty("localRepository", null);
        assertTrue(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void isGithubAction_localRepositoryMatches() {
        setSystemProperty("user.home", "/some/other/home");
        setSystemProperty("localRepository", EnvUtilForTests.GITHUB_HOME + "/someRepo");
        assertTrue(EnvUtilForTests.isGithubAction());
    }

    @Test
    public void isGithubAction_noMatch() {
        setSystemProperty("user.home", "/some/other/home");
        setSystemProperty("localRepository", "/another/repo");
        assertFalse(EnvUtilForTests.isGithubAction());
    }

    /* --------------------------------------------------------------------- */
    /*  OS detection helpers                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void isWindows_true() {
        setSystemProperty("os.name", "Windows 10");
        assertTrue(EnvUtilForTests.isWindows());
    }

    @Test
    public void isWindows_false() {
        setSystemProperty("os.name", "Linux");
        assertFalse(EnvUtilForTests.isWindows());
    }

    @Test
    public void isMac_true() {
        setSystemProperty("os.name", "Mac OS X");
        assertTrue(EnvUtilForTests.isMac());
    }

    @Test
    public void isMac_false() {
        setSystemProperty("os.name", "Windows 10");
        assertFalse(EnvUtilForTests.isMac());
    }

    @Test
    public void isLinux_true() {
        setSystemProperty("os.name", "Linux");
        assertTrue(EnvUtilForTests.isLinux());
    }

    @Test
    public void isLinux_false() {
        setSystemProperty("os.name", "Mac OS X");
        assertFalse(EnvUtilForTests.isLinux());
    }

    /* --------------------------------------------------------------------- */
    /*  isRunningOnSlowJenkins()                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void isRunningOnSlowJenkins_true() {
        setSystemProperty(CoreTestConstants.SLOW_JENKINS, "true");
        assertTrue(EnvUtilForTests.isRunningOnSlowJenkins());
    }

    @Test
    public void isRunningOnSlowJenkins_false() {
        setSystemProperty(CoreTestConstants.SLOW_JENKINS, null);
        assertFalse(EnvUtilForTests.isRunningOnSlowJenkins());
    }

    /* --------------------------------------------------------------------- */
    /*  getLocalHostName() & isLocalHostNameInList()                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void getLocalHostName_returnsNonNullOrNull() {
        // The method may legitimately return null if the host cannot be resolved.
        // The test only asserts that the return type is String (or null) and, when non‑null,
        // the string is not empty.
        String host = EnvUtilForTests.getLocalHostName();
        if (host != null) {
            assertFalse("Host name should not be empty", host.isEmpty());
        }
    }

    @Test
    public void isLocalHostNameInList_match() {
        String actualHost = EnvUtilForTests.getLocalHostName();
        // Guard against the unlikely case where the host cannot be resolved.
        if (actualHost == null) {
            // In that situation the method must return false for any list.
            assertFalse(EnvUtilForTests.isLocalHostNameInList(new String[]{ "any" }));
            return;
        }
        assertTrue(EnvUtilForTests.isLocalHostNameInList(new String[]{ actualHost }));
    }

    @Test
    public void isLocalHostNameInList_noMatch() {
        // Use a list that is very unlikely to contain the real host name.
        String[] unlikelyList = new String[]{ "nonexistent-host-12345", "another-fake-host" };
        assertFalse(EnvUtilForTests.isLocalHostNameInList(unlikelyList));
    }

    /* --------------------------------------------------------------------- */
    /*  getPathToBash()                                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void getPathToBash_onLinux() {
        setSystemProperty("os.name", "Linux");
        // Ensure the hostname‑based branch is not taken.
        // The actual host name is irrelevant because the Linux branch has priority.
        String result = EnvUtilForTests.getPathToBash();
        assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX, result);
    }

    @Test
    public void getPathToBash_nonLinuxReturnsNull() {
        setSystemProperty("os.name", "Windows 10");
        // The hard‑coded host list inside the method does not contain the real host name
        // in most CI environments, therefore the expected result is null.
        String result = EnvUtilForTests.getPathToBash();
        assertNull(result);
    }
}
