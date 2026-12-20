package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class EnvUtilForTests_isLocalHostNameInList_7_SBTest {

    @Test
    public void testIsLocalHostNameInList() {
        // Mock static method getLocalHostName() to control its return value
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {
            // Scenario 1: local host name is "myHost"
            mocked.when(EnvUtilForTests::getLocalHostName).thenReturn("myHost");

            // a) List contains the exact host name
            assertTrue(EnvUtilForTests.isLocalHostNameInList(new String[]{"other", "myHost", "another"}));

            // b) List contains the host name with different case (case‑insensitive match)
            assertTrue(EnvUtilForTests.isLocalHostNameInList(new String[]{"MYHOST"}));

            // c) List does not contain the host name
            assertFalse(EnvUtilForTests.isLocalHostNameInList(new String[]{"other", "another"}));

            // Scenario 2: getLocalHostName() returns null (e.g., hostname could not be resolved)
            mocked.when(EnvUtilForTests::getLocalHostName).thenReturn(null);

            // d) With a null local host name the method must always return false
            assertFalse(EnvUtilForTests.isLocalHostNameInList(new String[]{"any", "value"}));
            assertFalse(EnvUtilForTests.isLocalHostNameInList(new String[]{}));
        }
    }
}
