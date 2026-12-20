package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class EnvUtilForTests_isLocalHostNameInList_7_SBTest {

    @Test
    public void testIsLocalHostNameInList() {
        // Mock the static method getLocalHostName() to control its return value
        try (MockedStatic<EnvUtilForTests> mocked = Mockito.mockStatic(EnvUtilForTests.class)) {
            // Scenario 1: normal host name, exact match
            mocked.when(EnvUtilForTests::getLocalHostName).thenReturn("myHost");
            assertTrue("Should return true when the list contains the exact host name",
                    EnvUtilForTests.isLocalHostNameInList(new String[]{"other", "myHost", "another"}));

            // Scenario 2: case‑insensitive match
            assertTrue("Should return true for case‑insensitive match",
                    EnvUtilForTests.isLocalHostNameInList(new String[]{"MYHOST"}));

            // Scenario 3: host name not present
            assertFalse("Should return false when the host name is absent",
                    EnvUtilForTests.isLocalHostNameInList(new String[]{"other", "another"}));

            // Scenario 4: empty list
            assertFalse("Should return false for an empty host list",
                    EnvUtilForTests.isLocalHostNameInList(new String[]{}));

            // Scenario 5: getLocalHostName() returns null
            mocked.when(EnvUtilForTests::getLocalHostName).thenReturn(null);
            assertFalse("Should return false when local host name cannot be determined",
                    EnvUtilForTests.isLocalHostNameInList(new String[]{"myHost"}));
        }
    }
}
