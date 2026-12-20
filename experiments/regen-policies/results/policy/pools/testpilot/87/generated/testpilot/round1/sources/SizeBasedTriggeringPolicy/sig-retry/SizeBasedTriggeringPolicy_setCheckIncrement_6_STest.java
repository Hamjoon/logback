package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_setCheckIncrement_6_STest {

    @Test
    public void testSetCheckIncrement() throws Exception {
        // create a policy instance
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // define a non‑default check increment
        Duration increment = Duration.buildBySeconds(5);

        // invoke the method under test
        policy.setCheckIncrement(increment);

        // -----------------------------------------------------------------
        // 1. Verify that the policy reports the same Duration via its getter.
        //    (The private field name may differ between Logback versions,
        //     therefore we rely on the public accessor.)
        // -----------------------------------------------------------------
        Duration storedIncrement = policy.getCheckIncrement();
        assertEquals(
                "checkIncrement should be the value passed to setCheckIncrement()",
                increment,
                storedIncrement
        );

        // -----------------------------------------------------------------
        // 2. After start() the policy should create a SimpleInvocationGate
        //    that uses the same Duration.
        // -----------------------------------------------------------------
        policy.start();

        Field gateField = SizeBasedTriggeringPolicy.class.getDeclaredField("invocationGate");
        gateField.setAccessible(true);
        Object gate = gateField.get(policy);
        assertTrue(
                "invocationGate should be a SimpleInvocationGate after start()",
                gate instanceof SimpleInvocationGate
        );

        // 3. Verify that the SimpleInvocationGate holds the same Duration
        Field gateDurationField = SimpleInvocationGate.class.getDeclaredField("checkIncrement");
        gateDurationField.setAccessible(true);
        Duration gateDuration = (Duration) gateDurationField.get(gate);
        assertEquals(
                "SimpleInvocationGate should be configured with the same Duration",
                increment,
                gateDuration
        );
    }
}
