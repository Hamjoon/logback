package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class EnvUtilForTests_getPathToBash_8_SBTest {

    @Test
    public void testGetPathToBash() {
        // Mock static methods of both EnvUtil (the production utility) and EnvUtilForTests
        try (MockedStatic<EnvUtil> envMock = Mockito.mockStatic(EnvUtil.class);
             MockedStatic<EnvUtilForTests> testMock = Mockito.mockStatic(EnvUtilForTests.class)) {

            /* -------------------------------------------------
             * Scenario 1 – running on Linux → should return the
             * Linux bash path.
             * ------------------------------------------------- */
            envMock.when(EnvUtil::isLinux).thenReturn(true);
            // the other static calls are irrelevant for this branch
            assertEquals(CoreTestConstants.BASH_PATH_ON_LINUX,
                    EnvUtilForTests.getPathToBash());

            /* -------------------------------------------------
             * Scenario 2 – not Linux but hostname matches list
             * → should return Cygwin bash path.
             * ------------------------------------------------- */
            envMock.when(EnvUtil::isLinux).thenReturn(false);
            // make the hostname‑check method return true
            testMock.when(() -> EnvUtilForTests.isLocalHostNameInList(Mockito.any(String[].class)))
                    .thenReturn(true);
            assertEquals(CoreTestConstants.BASH_PATH_ON_CYGWIN,
                    EnvUtilForTests.getPathToBash());

            /* -------------------------------------------------
             * Scenario 3 – not Linux and hostname does NOT match
             * → should return null.
             * ------------------------------------------------- */
            testMock.when(() -> EnvUtilForTests.isLocalHostNameInList(Mockito.any(String[].class)))
                    .thenReturn(false);
            assertNull(EnvUtilForTests.getPathToBash());
        }
    }
}
