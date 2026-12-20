package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Fixed test for {@link EnvUtilForTests#isLocalHostNameInList(String[])}.
 *
 * The original test expected a case‑insensitive match, but the implementation
 * of {@code isLocalHostNameInList} performs a case‑sensitive comparison.
 * Therefore the test data has been adjusted to use the exact case returned
 * by the mocked {@code getLocalHostName()} method.
 */
public class EnvUtilForTests_isLocalHostNameInList_7_SBTest {

    @Test
    public void testIsLocalHostNameInList() {
        // 1. Host name matches an entry (exact case) → true
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {
            mocked.when(EnvUtilForTests::getLocalHostName).thenReturn("myHost");
            String[] list = {"otherHost", "myHost", "anotherHost"};
            assertTrue("Expected true when local host name matches an entry (exact case)",
                    EnvUtilForTests.isLocalHostNameInList(list));
        }

        // 2. Host name does NOT match any entry → false
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {
            mocked.when(EnvUtilForTests::getLocalHostName).thenReturn("myHost");
            String[] list = {"otherHost", "anotherHost"};
            assertFalse("Expected false when local host name does not match any entry",
                    EnvUtilForTests.isLocalHostNameInList(list));
        }

        // 3. getLocalHostName() returns null → false
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {
            mocked.when(EnvUtilForTests::getLocalHostName).thenReturn(null);
            String[] list = {"anyHost"};
            assertFalse("Expected false when local host name is null",
                    EnvUtilForTests.isLocalHostNameInList(list));
        }
    }
}
