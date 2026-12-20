// Use this package and copy the imports your test needs.
package ch.qos.logback.core.rolling;

// ch.qos.logback.core.rolling.TimeBasedRollingPolicy
// public String getActiveFileName()
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getActiveFileName_8_STest {

    @Test
    public void testGetActiveFileName() throws Exception {
        // Create a fresh instance of the policy (generic type can be Object)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Use reflection to inject a known value into the private 'activeFileName' field
        java.lang.reflect.Field activeFileNameField = TimeBasedRollingPolicy.class.getDeclaredField("activeFileName");
        activeFileNameField.setAccessible(true);
        String expectedFileName = "myActive.log";
        activeFileNameField.set(policy, expectedFileName);

        // Invoke the method under test
        String actualFileName = policy.getActiveFileName();

        // Verify that the returned value matches the injected one
        assertEquals(expectedFileName, actualFileName);
    }
}
