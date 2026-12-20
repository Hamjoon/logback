package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class EnvUtilForTests_getPathToBash_8_SBTest {

    @Test
    public void testGetPathToBash() {
        // Mock static methods of EnvUtilForTests
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {

            // Scenario 1: running on Linux → should return the Linux bash path
            mocked.when(EnvUtilForTests::isLinux).thenReturn(true);
            // other static call does not matter for this branch
            assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX,
                    EnvUtilForTests.getPathToBash());

            // Scenario 2: not Linux but hostname matches list → should return Cygwin bash path
            mocked.when(EnvUtilForTests::isLinux).thenReturn(false);
            mocked.when(() -> EnvUtilForTests.isLocalHostNameInList(Mockito.any(String[].class)))
                  .thenReturn(true);
            assertEquals(CoreTestConstants.BASH_PATH_ON_CYGWIN,
                    EnvUtilForTests.getPathToBash());

            // Scenario 3: not Linux and hostname does NOT match → should return null
            mocked.when(() -> EnvUtilForTests.isLocalHostNameInList(Mockito.any(String[].class)))
                  .thenReturn(false);
            assertNull(EnvUtilForTests.getPathToBash());
        }
    }
}
