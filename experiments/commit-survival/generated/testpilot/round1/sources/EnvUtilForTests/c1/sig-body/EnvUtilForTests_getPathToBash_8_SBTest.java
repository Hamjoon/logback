package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class EnvUtilForTests_getPathToBash_8_SBTest {

    @Test
    public void testGetPathToBash() {
        // 1. Linux environment – should return the Linux bash path
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {
            mocked.when(EnvUtilForTests::isLinux).thenReturn(true);
            mocked.when(() -> EnvUtilForTests.isLocalHostNameInList(Mockito.any(String[].class)))
                  .thenReturn(false);
            String result = EnvUtilForTests.getPathToBash();
            assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX, result);
        }

        // 2. Non‑Linux but hostname matches Cygwin list – should return the Cygwin bash path
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {
            mocked.when(EnvUtilForTests::isLinux).thenReturn(false);
            mocked.when(() -> EnvUtilForTests.isLocalHostNameInList(Mockito.any(String[].class)))
                  .thenReturn(true);
            String result = EnvUtilForTests.getPathToBash();
            assertEquals(CoreTestConstants.BASH_PATH_ON_CYGWIN, result);
        }

        // 3. Neither Linux nor matching hostname – should return null
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {
            mocked.when(EnvUtilForTests::isLinux).thenReturn(false);
            mocked.when(() -> EnvUtilForTests.isLocalHostNameInList(Mockito.any(String[].class)))
                  .thenReturn(false);
            String result = EnvUtilForTests.getPathToBash();
            assertNull(result);
        }
    }
}
