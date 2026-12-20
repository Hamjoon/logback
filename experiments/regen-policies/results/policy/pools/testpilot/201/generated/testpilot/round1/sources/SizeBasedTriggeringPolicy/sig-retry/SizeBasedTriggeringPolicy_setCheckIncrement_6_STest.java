package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_setCheckIncrement_6_STest {

    @Test
    public void testSetCheckIncrement() throws Exception {
        // Arrange: create a fresh policy instance
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Use a non‑default duration (e.g. 1 second + 250 ms)
        Duration expectedDuration = Duration.buildByMilliseconds(1250L);

        // Act: set the check increment
        policy.setCheckIncrement(expectedDuration);

        // --------------------------------------------------------------------
        // Verify internal state via reflection
        // --------------------------------------------------------------------
        // 1. The private field `checkIncrement` must hold the exact Duration we set
        Field checkIncField = SizeBasedTriggeringPolicy.class.getDeclaredField("checkIncrement");
        checkIncField.setAccessible(true);
        Object actualDuration = checkIncField.get(policy);
        assertEquals("checkIncrement field should be set to the supplied Duration",
                expectedDuration, actualDuration);

        // 2. The private field `gate` must be a SimpleInvocationGate that uses the same Duration
        // The `gate` field is declared in the superclass (TriggeringPolicyBase), so we need to
        // look it up there if it is not present directly on SizeBasedTriggeringPolicy.
        Field gateField;
        try {
            gateField = SizeBasedTriggeringPolicy.class.getDeclaredField("gate");
        } catch (NoSuchFieldException e) {
            gateField = SizeBasedTriggeringPolicy.class.getSuperclass()
                    .getDeclaredField("gate");
        }
        gateField.setAccessible(true);
        Object gateObj = gateField.get(policy);
        assertTrue("gate should be an instance of SimpleInvocationGate", gateObj instanceof SimpleInvocationGate);
        SimpleInvocationGate simpleGate = (SimpleInvocationGate) gateObj;

        // SimpleInvocationGate stores the duration in a private field named `duration`
        Field durationField = SimpleInvocationGate.class.getDeclaredField("duration");
        durationField.setAccessible(true);
        Duration gateDuration = (Duration) durationField.get(simpleGate);
        assertEquals("SimpleInvocationGate should be configured with the same Duration",
                expectedDuration, gateDuration);
    }
}
