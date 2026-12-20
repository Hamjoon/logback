package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isRunningOnSlowJenkins_5_STest {

    @Test
    public void testIsRunningOnSlowJenkins() {
        // Preserve the original value (if any) so we can restore it after the test.
        String original = System.getProperty("slowJenkins");
        try {
            // 1. When the property is set to "true" the method must return true.
            System.setProperty("slowJenkins", "true");
            assertTrue("Expected true when system property slowJenkins is \"true\"",
                    EnvUtilForTests.isRunningOnSlowJenkins());

            // 2. When the property is set to any other value the method must also return true
            //    (the current implementation only checks for the presence of the property).
            System.setProperty("slowJenkins", "false");
            assertTrue("Expected true when system property slowJenkins is set to any value (e.g., \"false\")",
                    EnvUtilForTests.isRunningOnSlowJenkins());

            // 3. When the property is not defined the method must return false.
            System.clearProperty("slowJenkins");
            assertFalse("Expected false when system property slowJenkins is not defined",
                    EnvUtilForTests.isRunningOnSlowJenkins());
        } finally {
            // Restore the original state to avoid side‑effects for other tests.
            if (original != null) {
                System.setProperty("slowJenkins", original);
            } else {
                System.clearProperty("slowJenkins");
            }
        }
    }
}
