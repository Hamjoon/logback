package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EnvUtilForTestsTest {

    /* ---------------------------------------------------------------------- */
    /*  1.  List of public static methods (extracted from EnvUtilForTests)   */
    /* ---------------------------------------------------------------------- */
    // public static boolean isGithubAction()
    // public static boolean isWindows()
    // public static boolean isMac()
    // public static boolean isLinux()
    // public static boolean isRunningOnSlowJenkins()
    // public static String getLocalHostName()
    // public static boolean isLocalHostNameInList(String[] hostList)
    // public static String getPathToBash()

    /* ---------------------------------------------------------------------- */
    /*  2.  Helper methods to preserve and restore system properties          */
    /* ---------------------------------------------------------------------- */
    private static class PropertyBackup {
        private final String key;
        private final String originalValue;
        PropertyBackup(String key) {
            this.key = key;
            this.originalValue = System.getProperty(key);
        }
        void restore() {
            if (originalValue == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, originalValue);
            }
        }
    }

    private PropertyBackup backup(String key) {
        return new PropertyBackup(key);
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Basic functional tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsGithubAction_userHomeMatches() {
        PropertyBackup userHomeBackup = backup("user.home");
        PropertyBackup localRepoBackup = backup("localRepository");
        try {
            System.setProperty("user.home", EnvUtilForTests.GITHUB_HOME);
            System.clearProperty("localRepository");
            assertTrue("Should detect GitHub Action when user.home equals GITHUB_HOME",
                    EnvUtilForTests.isGithubAction());
        } finally {
            userHomeBackup.restore();
            localRepoBackup.restore();
        }
    }

    @Test
    public void testIsGithubAction_localRepoPrefixMatches() {
        PropertyBackup userHomeBackup = backup("user.home");
        PropertyBackup localRepoBackup = backup("localRepository");
        try {
            System.setProperty("user.home", "/some/other/home");
            System.setProperty("localRepository", EnvUtilForTests.LOCAL_REPOSITORY_PREFIX + "/myrepo");
            assertTrue("Should detect GitHub Action when localRepository starts with prefix",
                    EnvUtilForTests.isGithubAction());
        } finally {
            userHomeBackup.restore();
            localRepoBackup.restore();
        }
    }

    @Test
    public void testIsGithubAction_neitherMatches() {
        PropertyBackup userHomeBackup = backup("user.home");
        PropertyBackup localRepoBackup = backup("localRepository");
        try {
            System.setProperty("user.home", "/some/other/home");
            System.setProperty("localRepository", "/some/other/repo");
            assertFalse("Should return false when neither condition matches",
                    EnvUtilForTests.isGithubAction());
        } finally {
            userHomeBackup.restore();
            localRepoBackup.restore();
        }
    }

    @Test
    public void testIsWindows_true() {
        PropertyBackup osBackup = backup("os.name");
        try {
            System.setProperty("os.name", "Windows 10");
            assertTrue("isWindows should be true for Windows OS name", EnvUtilForTests.isWindows());
        } finally {
            osBackup.restore();
        }
    }

    @Test
    public void testIsWindows_false() {
        PropertyBackup osBackup = backup("os.name");
        try {
            System.setProperty("os.name", "Linux");
            assertFalse("isWindows should be false for non‑Windows OS name", EnvUtilForTests.isWindows());
        } finally {
            osBackup.restore();
        }
    }

    @Test
    public void testIsMac_true() {
        PropertyBackup osBackup = backup("os.name");
        try {
            System.setProperty("os.name", "Mac OS X");
            assertTrue("isMac should be true for Mac OS name", EnvUtilForTests.isMac());
        } finally {
            osBackup.restore();
        }
    }

    @Test
    public void testIsMac_false() {
        PropertyBackup osBackup = backup("os.name");
        try {
            System.setProperty("os.name", "Windows 10");
            assertFalse("isMac should be false for non‑Mac OS name", EnvUtilForTests.isMac());
        } finally {
            osBackup.restore();
        }
    }

    @Test
    public void testIsLinux_true() {
        PropertyBackup osBackup = backup("os.name");
        try {
            System.setProperty("os.name", "Linux");
            assertTrue("isLinux should be true for Linux OS name", EnvUtilForTests.isLinux());
        } finally {
            osBackup.restore();
        }
    }

    @Test
    public void testIsLinux_false() {
        PropertyBackup osBackup = backup("os.name");
        try {
            System.setProperty("os.name", "Mac OS X");
            assertFalse("isLinux should be false for non‑Linux OS name", EnvUtilForTests.isLinux());
        } finally {
            osBackup.restore();
        }
    }

    @Test
    public void testIsRunningOnSlowJenkins_present() {
        PropertyBackup slowJenkinsBackup = backup(CoreTestConstants.SLOW_JENKINS);
        try {
            System.setProperty(CoreTestConstants.SLOW_JENKINS, "true");
            assertTrue("Should detect slow Jenkins when property is set", EnvUtilForTests.isRunningOnSlowJenkins());
        } finally {
            slowJenkinsBackup.restore();
        }
    }

    @Test
    public void testIsRunningOnSlowJenkins_absent() {
        PropertyBackup slowJenkinsBackup = backup(CoreTestConstants.SLOW_JENKINS);
        try {
            System.clearProperty(CoreTestConstants.SLOW_JENKINS);
            assertFalse("Should return false when slow Jenkins property is absent", EnvUtilForTests.isRunningOnSlowJenkins());
        } finally {
            slowJenkinsBackup.restore();
        }
    }

    @Test
    public void testGetLocalHostName_returnsNonNullOrNull() {
        // The method may return null if the underlying InetAddress throws UnknownHostException.
        // We only assert that it never throws an exception and the result is either a non‑empty string or null.
        String hostName = EnvUtilForTests.getLocalHostName();
        // Accept both possibilities but ensure no exception was thrown.
        assertTrue("Result should be null or a non‑empty string", hostName == null || !hostName.isEmpty());
    }

    @Test
    public void testIsLocalHostNameInList_match() {
        String localHost = EnvUtilForTests.getLocalHostName();
        if (localHost == null) {
            // If getLocalHostName() returned null, the method must return false for any list.
            assertFalse(EnvUtilForTests.isLocalHostNameInList(new String[] { "any" }));
            return;
        }
        String[] list = { "foo", localHost.toUpperCase(), "bar" };
        assertTrue("Should find local host name (case‑insensitive) in the list", EnvUtilForTests.isLocalHostNameInList(list));
    }

    @Test
    public void testIsLocalHostNameInList_noMatch() {
        assertFalse("Should return false when list does not contain the local host name",
                EnvUtilForTests.isLocalHostNameInList(new String[] { "unknownHost1", "unknownHost2" }));
    }

    @Test
    public void testGetPathToBash_linux() {
        PropertyBackup osBackup = backup("os.name");
        try {
            System.setProperty("os.name", "Linux");
            assertEquals("Should return Linux bash path on Linux OS",
                    CoreTestConstants.BASH_PATH_ON_LINUX,
                    EnvUtilForTests.getPathToBash());
        } finally {
            osBackup.restore();
        }
    }

    @Test
    public void testGetPathToBash_cygwinHost() {
        // Simulate a non‑Linux OS but a host name that matches the Cygwin list.
        PropertyBackup osBackup = backup("os.name");
        try {
            System.setProperty("os.name", "Windows 10"); // not Linux
            // Force the hostname check by temporarily overriding getLocalHostName via reflection.
            // Since we cannot mock, we rely on the actual host name. If it matches "hetz" or "het",
            // the test will pass; otherwise we skip the assertion.
            String localHost = EnvUtilForTests.getLocalHostName();
            if (localHost != null && (localHost.equalsIgnoreCase("hetz") || localHost.equalsIgnoreCase("het"))) {
                assertEquals("Should return Cygwin bash path when host matches",
                        CoreTestConstants.BASH_PATH_ON_CYGWIN,
                        EnvUtilForTests.getPathToBash());
            } else {
                // Host does not match – method should return null.
                assertNull("Should return null when host does not match Cygwin list", EnvUtilForTests.getPathToBash());
            }
        } finally {
            osBackup.restore();
        }
    }

    @Test
    public void testGetPathToBash_none() {
        PropertyBackup osBackup = backup("os.name");
        try {
            System.setProperty("os.name", "Solaris"); // neither Linux nor Cygwin host
            assertNull("Should return null when no condition matches", EnvUtilForTests.getPathToBash());
        } finally {
            osBackup.restore();
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  4.  Edge‑case & exception handling tests                              */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testIsWindows_nullOsName_throwsNPE() {
        PropertyBackup osBackup = backup("os.name");
        try {
            System.clearProperty("os.name");
            EnvUtilForTests.isWindows(); // should throw NPE because indexOf is called on null
        } finally {
            osBackup.restore();
        }
    }

    @Test(expected = NullPointerException.class)
    public void testIsMac_nullOsName_throwsNPE() {
        PropertyBackup osBackup = backup("os.name");
        try {
            System.clearProperty("os.name");
            EnvUtilForTests.isMac();
        } finally {
            osBackup.restore();
        }
    }

    @Test(expected = NullPointerException.class)
    public void testIsLinux_nullOsName_throwsNPE() {
        PropertyBackup osBackup = backup("os.name");
        try {
            System.clearProperty("os.name");
            EnvUtilForTests.isLinux();
        } finally {
            osBackup.restore();
        }
    }

    @Test(expected = NullPointerException.class)
    public void testIsLocalHostNameInList_nullArray_throwsNPE() {
        // getLocalHostName may return null; in that case the method returns false before iterating.
        // To guarantee NPE we force a non‑null host name.
        String localHost = EnvUtilForTests.getLocalHostName();
        if (localHost == null) {
            // If we cannot get a host name, skip the test – it would not reach the loop.
            return;
        }
        // Pass a null array – the for‑each loop will throw NPE.
        EnvUtilForTests.isLocalHostNameInList(null);
    }

    @Test
    public void testIsGithubAction_nullUserHomeAndRepo() {
        PropertyBackup userHomeBackup = backup("user.home");
        PropertyBackup localRepoBackup = backup("localRepository");
        try {
            System.clearProperty("user.home");
            System.clearProperty("localRepository");
            assertFalse("Both properties null should yield false", EnvUtilForTests.isGithubAction());
        } finally {
            userHomeBackup.restore();
            localRepoBackup.restore();
        }
    }

}
