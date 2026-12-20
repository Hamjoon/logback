package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isRunningOnSlowJenkins_5_SBTest {

    // The key used by EnvUtilForTests to detect a slow Jenkins environment.
    // This mirrors the value defined in CoreTestConstants.SLOW_JENKINS.
    private static final String SLOW_JENKINS = "logback.slowJenkins";

    @Test
    public void testIsRunningOnSlowJenkins() {
        String key = SLOW_JENKINS;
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
