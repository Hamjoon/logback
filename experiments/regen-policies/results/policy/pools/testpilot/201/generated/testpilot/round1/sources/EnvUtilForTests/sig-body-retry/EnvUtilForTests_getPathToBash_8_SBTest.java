package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class EnvUtilForTests_getPathToBash_8_SBTest {

    // Values taken from the original CoreTestConstants in Logback
    private static final String BASH_PATH_ON_LINUX = "/bin/bash";
    private static final String BASH_PATH_ON_CYGWIN = "c:\\cygwin\\bin\\bash.exe";

    @Test
    public void testGetPathToBash() {
        // Mock static methods of EnvUtilForTests
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {

            // -----------------------------------------------------------------
            // Scenario 1: running on Linux -> should return the Linux bash path
            // -----------------------------------------------------------------
            mocked.when(EnvUtilForTests::isLinux).thenReturn(true);
            mocked.when(() -> EnvUtilForTests.isLocalHostNameInList(Mockito.any(String[].class)))
                  .thenReturn(false); // irrelevant when isLinux() is true
            assertEquals("Expected Linux bash path when isLinux() returns true",
                         BASH_PATH_ON_LINUX,
                         EnvUtilForTests.getPathToBash());

            // -----------------------------------------------------------------
            // Scenario 2: not Linux but hostname matches Cygwin list -> Cygwin path
            // -----------------------------------------------------------------
            mocked.reset(); // clear previous stubbings
            mocked.when(EnvUtilForTests::isLinux).thenReturn(false);
            mocked.when(() -> EnvUtilForTests.isLocalHostNameInList(Mockito.any(String[].class)))
                  .thenReturn(true);
            assertEquals("Expected Cygwin bash path when hostname is in the list",
                         BASH_PATH_ON_CYGWIN,
                         EnvUtilForTests.getPathToBash());

            // -----------------------------------------------------------------
            // Scenario 3: neither Linux nor matching hostname -> null
            // -----------------------------------------------------------------
            mocked.reset();
            mocked.when(EnvUtilForTests::isLinux).thenReturn(false);
            mocked.when(() -> EnvUtilForTests.isLocalHostNameInList(Mockito.any(String[].class)))
                  .thenReturn(false);
            assertNull("Expected null when not Linux and hostname not in list",
                       EnvUtilForTests.getPathToBash());
        }
    }
}
