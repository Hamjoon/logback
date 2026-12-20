package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Fixed test for {@link EnvUtilForTests#getPathToBash()}.
 *
 * <p>The original test failed because mocking {@code EnvUtilForTests} with
 * {@code Mockito.mockStatic(...)} also mocked {@code getPathToBash()} itself,
 * causing it to return {@code null} (the default for unstubbed methods).  The
 * fix is to explicitly tell the mock to invoke the real implementation for
 * {@code getPathToBash()} while still stubbing the helper methods
 * {@code isLinux()} and {@code isLocalHostNameInList(...)}.</p>
 */
public class EnvUtilForTests_getPathToBash_8_SBTest {

    @Test
    public void testGetPathToBash() {
        // -----------------------------------------------------------------
        // 1. Linux environment – should return the Linux bash path
        // -----------------------------------------------------------------
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {
            // stub the helper methods
            mocked.when(EnvUtilForTests::isLinux).thenReturn(true);
            mocked.when(() -> EnvUtilForTests.isLocalHostNameInList(Mockito.any(String[].class)))
                  .thenReturn(false);
            // make the method under test call the real implementation
            mocked.when(EnvUtilForTests::getPathToBash).thenCallRealMethod();

            String result = EnvUtilForTests.getPathToBash();
            assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX, result);
        }

        // -----------------------------------------------------------------
        // 2. Non‑Linux but hostname matches Cygwin list – should return the Cygwin bash path
        // -----------------------------------------------------------------
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {
            mocked.when(EnvUtilForTests::isLinux).thenReturn(false);
            mocked.when(() -> EnvUtilForTests.isLocalHostNameInList(Mockito.any(String[].class)))
                  .thenReturn(true);
            mocked.when(EnvUtilForTests::getPathToBash).thenCallRealMethod();

            String result = EnvUtilForTests.getPathToBash();
            assertEquals(CoreTestConstants.BASH_PATH_ON_CYGWIN, result);
        }

        // -----------------------------------------------------------------
        // 3. Neither Linux nor matching hostname – should return null
        // -----------------------------------------------------------------
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {
            mocked.when(EnvUtilForTests::isLinux).thenReturn(false);
            mocked.when(() -> EnvUtilForTests.isLocalHostNameInList(Mockito.any(String[].class)))
                  .thenReturn(false);
            mocked.when(EnvUtilForTests::getPathToBash).thenCallRealMethod();

            String result = EnvUtilForTests.getPathToBash();
            assertNull(result);
        }
    }
}
