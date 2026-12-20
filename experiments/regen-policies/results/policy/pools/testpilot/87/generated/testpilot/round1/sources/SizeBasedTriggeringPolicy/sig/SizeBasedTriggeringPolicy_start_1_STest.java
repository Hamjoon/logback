package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests the {@link SizeBasedTriggeringPolicy#start()} method.
 */
public class SizeBasedTriggeringPolicy_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Create a policy instance and configure a valid max file size.
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setMaxFileSize(FileSize.valueOf("10KB"));

        // Before start the policy must not be started.
        assertFalse(policy.isStarted());

        // Invoke start().
        policy.start();

        // After a proper configuration the policy should be started.
        assertTrue("Policy should be started after a valid maxFileSize is set", policy.isStarted());

        // The maxFileSize getter should return the value we set.
        assertEquals("The maxFileSize should be the one configured before start()", 
                     FileSize.valueOf("10KB"), policy.getMaxFileSize());

        // Verify that the default InvocationGate is a SimpleInvocationGate.
        Field gateField = SizeBasedTriggeringPolicy.class.getDeclaredField("invocationGate");
        gateField.setAccessible(true);
        Object gate = gateField.get(policy);
        assertThat("Default InvocationGate should be a SimpleInvocationGate", 
                   gate, Matchers.instanceOf(SimpleInvocationGate.class));
    }
}
