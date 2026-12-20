package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreTestConstants;
import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isRunningOnSlowJenkins_5_SBTest {

    @Test
    public void testIsRunningOnSlowJenkins() {
        String key = CoreTestConstants.SLOW_JENKINS;
        String original = System.getProperty(key);
        try {
            // When the property is not set, the method should return false
            System.clearProperty(key);
            assertFalse("Expected false when property is absent", EnvUtilForTests.isRunningOnSlowJenkins());

            // When the property is set (value does not matter), the method should return true
            System.setProperty(key, "anyValue");
            assertTrue("Expected true when property is present", EnvUtilForTests.isRunningOnSlowJenkins());
        } finally {
            // Restore original state to avoid side‑effects for other tests
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
