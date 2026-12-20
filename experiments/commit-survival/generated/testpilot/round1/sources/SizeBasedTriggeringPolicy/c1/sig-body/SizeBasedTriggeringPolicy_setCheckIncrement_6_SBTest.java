package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.DefaultInvocationGate;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_setCheckIncrement_6_SBTest {

    @Test
    public void testSetCheckIncrement() throws Exception {
        // Create the policy instance
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // -----------------------------------------------------------------
        // 1. Verify default state (no check increment set)
        // -----------------------------------------------------------------
        Field gateField = SizeBasedTriggeringPolicy.class.getDeclaredField("invocationGate");
        gateField.setAccessible(true);
        InvocationGate defaultGate = (InvocationGate) gateField.get(policy);
        // The default gate should be the singleton DefaultInvocationGate
        assertSame("Default gate should be used before any checkIncrement is set",
                DefaultInvocationGate.INSTANCE, defaultGate);

        // -----------------------------------------------------------------
        // 2. Set a non‑null check increment and verify internal changes
        // -----------------------------------------------------------------
        Duration increment = Duration.buildByMilliseconds(250L);
        policy.setCheckIncrement(increment);

        // The private field 'checkIncrement' must now hold the same instance
        Field incField = SizeBasedTriggeringPolicy.class.getDeclaredField("checkIncrement");
        incField.setAccessible(true);
        Duration storedInc = (Duration) incField.get(policy);
        assertSame("checkIncrement field should store the supplied Duration", increment, storedInc);

        // The invocation gate must now be a SimpleInvocationGate with the same duration
        InvocationGate gateAfterSet = (InvocationGate) gateField.get(policy);
        assertTrue("Invocation gate should be a SimpleInvocationGate after setting checkIncrement",
                gateAfterSet instanceof SimpleInvocationGate);
        SimpleInvocationGate simpleGate = (SimpleInvocationGate) gateAfterSet;
        assertEquals("SimpleInvocationGate should be configured with the supplied duration",
                increment.getMilliseconds(), simpleGate.getDuration().getMilliseconds());

        // -----------------------------------------------------------------
        // 3. Set a null check increment and verify it reverts to the default gate
        // -----------------------------------------------------------------
        policy.setCheckIncrement(null);
        InvocationGate gateAfterNull = (InvocationGate) gateField.get(policy);
        assertSame("Invocation gate should revert to DefaultInvocationGate when checkIncrement is null",
                DefaultInvocationGate.INSTANCE, gateAfterNull);
    }
}
