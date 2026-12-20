package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.DefaultInvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;

import java.time.Duration;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // ---------- scenario 1 : checkIncrement is set ----------
        SizeBasedTriggeringPolicy<Object> policyWithIncrement = new SizeBasedTriggeringPolicy<>();
        // In recent Logback versions the setter expects a java.time.Duration
        policyWithIncrement.setCheckIncrement(Duration.ofSeconds(4));
        policyWithIncrement.start();

        // obtain the protected field 'invocationGate' from the superclass (TriggeringPolicyBase)
        java.lang.reflect.Field gateField = SizeBasedTriggeringPolicy.class
                .getSuperclass()
                .getDeclaredField("invocationGate");
        gateField.setAccessible(true);
        Object gate1 = gateField.get(policyWithIncrement);

        // it must be a SimpleInvocationGate
        assertTrue("InvocationGate should be SimpleInvocationGate when checkIncrement is set",
                gate1 instanceof SimpleInvocationGate);

        // verify that the increment stored inside SimpleInvocationGate equals the value we set
        java.lang.reflect.Field incField = SimpleInvocationGate.class
                .getDeclaredField("checkIncrement");
        incField.setAccessible(true);
        int actualIncrement = (int) incField.get(gate1);
        assertEquals("SimpleInvocationGate should hold the configured increment",
                4, actualIncrement);

        // policy should be marked as started
        assertTrue("Policy should be started after start()", policyWithIncrement.isStarted());

        // ---------- scenario 2 : checkIncrement is NOT set ----------
        SizeBasedTriggeringPolicy<Object> policyDefault = new SizeBasedTriggeringPolicy<>();
        policyDefault.start();

        Object gate2 = gateField.get(policyDefault);

        // it must be a DefaultInvocationGate
        assertTrue("InvocationGate should be DefaultInvocationGate when checkIncrement is not set",
                gate2 instanceof DefaultInvocationGate);

        // policy should also be marked as started
        assertTrue("Policy should be started after start()", policyDefault.isStarted());
    }
}
