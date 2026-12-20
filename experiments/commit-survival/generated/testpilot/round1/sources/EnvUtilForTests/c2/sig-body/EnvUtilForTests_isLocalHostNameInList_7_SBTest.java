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
            // Scenario 1: local host name is "myhost" and the list contains a case‑insensitive match
            mocked.when(EnvUtilForTests::getLocalHostName).thenReturn("myhost");
            assertTrue("Should return true when list contains a case‑insensitive match",
                    EnvUtilForTests.isLocalHostNameInList(new String[]{"other", "MyHost"}));

            // Scenario 2: list does not contain the local host name
            assertFalse("Should return false when list does not contain the local host name",
                    EnvUtilForTests.isLocalHostNameInList(new String[]{"other", "another"}));

            // Scenario 3: getLocalHostName() returns null – method must return false regardless of list content
            mocked.when(EnvUtilForTests::getLocalHostName).thenReturn(null);
            assertFalse("Should return false when local host name is null",
                    EnvUtilForTests.isLocalHostNameInList(new String[]{"myhost", "any"}));
        }
    }
}
