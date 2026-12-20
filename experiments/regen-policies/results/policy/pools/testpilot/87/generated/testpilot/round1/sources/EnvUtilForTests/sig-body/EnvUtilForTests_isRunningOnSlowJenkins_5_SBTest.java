package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreTestConstants;
import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isRunningOnSlowJenkins_5_SBTest {

    @Test
    public void testIsRunningOnSlowJenkins() {
        String key = CoreTestConstants.SLOW_JENKINS;
        String originalValue = System.getProperty(key);
        try {
            // Case 1: property not set → should return false
            System.clearProperty(key);
            assertFalse("Expected false when property is absent", EnvUtilForTests.isRunningOnSlowJenkins());

            // Case 2: property set (any value) → should return true
            System.setProperty(key, "true");
            assertTrue("Expected true when property is present", EnvUtilForTests.isRunningOnSlowJenkins());
        } finally {
            // Restore original state to avoid side‑effects for other tests
            if (originalValue != null) {
                System.setProperty(key, originalValue);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
