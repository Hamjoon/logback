package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.DefaultInvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // 1. Policy without a checkIncrement – the default gate must stay
        // -----------------------------------------------------------------
        SizeBasedTriggeringPolicy<Object> policyNoInc = new SizeBasedTriggeringPolicy<>();
        assertFalse("policy should not be started yet", policyNoInc.isStarted());

        // the protected field 'invocationGate' lives in TriggeringPolicyBase
        Field gateField = SizeBasedTriggeringPolicy.class.getSuperclass()
                .getDeclaredField("invocationGate");
        gateField.setAccessible(true);

        Object gateBeforeStart = gateField.get(policyNoInc);
        assertTrue("default gate must be a DefaultInvocationGate before start",
                gateBeforeStart instanceof DefaultInvocationGate);

        policyNoInc.start();

        assertTrue("policy must be started after start()", policyNoInc.isStarted());
        Object gateAfterStart = gateField.get(policyNoInc);
        assertTrue("gate must remain a DefaultInvocationGate when no checkIncrement is set",
                gateAfterStart instanceof DefaultInvocationGate);

        // -----------------------------------------------------------------
        // 2. Policy with a checkIncrement – a SimpleInvocationGate must be created
        // -----------------------------------------------------------------
        SizeBasedTriggeringPolicy<Object> policyWithInc = new SizeBasedTriggeringPolicy<>();

        // Try to use the public setter; if it does not exist, fall back to reflection.
        try {
            policyWithInc.getClass()
                    .getMethod("setCheckIncrement", long.class)
                    .invoke(policyWithInc, 7L);
        } catch (NoSuchMethodException ignored) {
            Field incField = SizeBasedTriggeringPolicy.class.getDeclaredField("checkIncrement");
            incField.setAccessible(true);
            incField.setLong(policyWithInc, 7L);
        }

        policyWithInc.start();

        assertTrue("policy must be started after start()", policyWithInc.isStarted());

        Object gateAfterInc = gateField.get(policyWithInc);
        assertTrue("gate must be a SimpleInvocationGate when checkIncrement is set",
                gateAfterInc instanceof SimpleInvocationGate);

        // Verify that the SimpleInvocationGate holds the same increment we supplied.
        Field incFieldInGate = SimpleInvocationGate.class.getDeclaredField("checkIncrement");
        incFieldInGate.setAccessible(true);
        long actualIncrement = incFieldInGate.getLong(gateAfterInc);
        assertEquals("SimpleInvocationGate should contain the configured increment",
                7L, actualIncrement);
    }
}
