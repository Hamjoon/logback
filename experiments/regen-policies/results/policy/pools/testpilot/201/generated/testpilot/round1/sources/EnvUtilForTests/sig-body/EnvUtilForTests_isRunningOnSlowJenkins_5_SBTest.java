package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreTestConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isRunningOnSlowJenkins_5_SBTest {

    @Test
    public void testIsRunningOnSlowJenkins() {
        // Preserve the original value (if any) so we don't affect other tests.
        String original = System.getProperty(CoreTestConstants.SLOW_JENKINS);
        try {
            // Ensure the property is not set → method should return false.
            System.clearProperty(CoreTestConstants.SLOW_JENKINS);
            assertFalse("Expected false when property is absent",
                    EnvUtilForTests.isRunningOnSlowJenkins());

            // Set the property to any non‑null value → method should return true.
            System.setProperty(CoreTestConstants.SLOW_JENKINS, "true");
            assertTrue("Expected true when property is present",
                    EnvUtilForTests.isRunningOnSlowJenkins());
        } finally {
            // Restore the original state.
            if (original != null) {
                System.setProperty(CoreTestConstants.SLOW_JENKINS, original);
            } else {
                System.clearProperty(CoreTestConstants.SLOW_JENKINS);
            }
        }
    }
}
