package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class TimeBasedRollingPolicy_getActiveFileName_8_STest {

    @Test
    public void testGetActiveFileName() throws Exception {
        // Create a fresh instance of the policy (generic type can be Object)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // The field 'activeFileName' is declared in a superclass (RollingPolicyBase),
        // so we have to walk up the class hierarchy to find it.
        Class<?> clazz = TimeBasedRollingPolicy.class;
        Field activeFileNameField = null;
        while (clazz != null) {
            try {
                activeFileNameField = clazz.getDeclaredField("activeFileName");
                break;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        // sanity check – the field must have been found
        assertNotNull("Field 'activeFileName' not found in class hierarchy", activeFileNameField);

        // Make the private field accessible and inject a known value
        activeFileNameField.setAccessible(true);
        String expectedFileName = "myActive.log";
        activeFileNameField.set(policy, expectedFileName);

        // Invoke the method under test
        String actualFileName = policy.getActiveFileName();

        // Verify that the returned value matches the injected one
        assertEquals(expectedFileName, actualFileName);
    }
}
