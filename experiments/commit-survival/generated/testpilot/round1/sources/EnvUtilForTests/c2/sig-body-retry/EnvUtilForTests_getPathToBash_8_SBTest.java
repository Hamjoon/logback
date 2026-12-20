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
 * The original test only stubbed {@code isLinux()} and {@code isLocalHostNameInList(...)}.
 * However {@code getPathToBash()} also checks {@code isCygwin()}.  Without stubbing that
 * method the Cygwin branch never executes, causing the assertion to fail.
 *
 * This version stubs {@code isCygwin()} where appropriate and keeps the original
 * package and class name unchanged.
 */
public class EnvUtilForTests_getPathToBash_8_SBTest {

    @Test
    public void testGetPathToBash() {
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {

            // ---------- Scenario 1: Linux ----------
            mocked.when(EnvUtilForTests::isLinux).thenReturn(true);
            // other static calls are irrelevant for the Linux path, but we stub them to avoid
            // accidental NPEs if the implementation checks them.
            mocked.when(EnvUtilForTests::isCygwin).thenReturn(false);
            mocked.when(() -> EnvUtilForTests.isLocalHostNameInList(Mockito.<String[]>any()))
                  .thenReturn(false);
            String result = EnvUtilForTests.getPathToBash();
            assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX, result);

            // ---------- Scenario 2: Cygwin (hostname matches) ----------
            mocked.reset(); // clear previous stubbings
            mocked.when(EnvUtilForTests::isLinux).thenReturn(false);
            mocked.when(EnvUtilForTests::isCygwin).thenReturn(true);
            mocked.when(() -> EnvUtilForTests.isLocalHostNameInList(Mockito.<String[]>any()))
                  .thenReturn(true);
            result = EnvUtilForTests.getPathToBash();
            assertEquals(CoreTestConstants.BASH_PATH_ON_CYGWIN, result);

            // ---------- Scenario 3: Neither Linux nor matching hostname ----------
            mocked.reset();
            mocked.when(EnvUtilForTests::isLinux).thenReturn(false);
            mocked.when(EnvUtilForTests::isCygwin).thenReturn(true); // Cygwin present but hostname does NOT match
            mocked.when(() -> EnvUtilForTests.isLocalHostNameInList(Mockito.<String[]>any()))
                  .thenReturn(false);
            result = EnvUtilForTests.getPathToBash();
            assertNull(result);
        }
    }
}
