package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.DefaultInvocationGate;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code start()} method of {@link SizeBasedTriggeringPolicy}.
 * The method should create a {@link SimpleInvocationGate} when a
 * {@code checkIncrement} is configured, otherwise it should leave the
 * default {@link DefaultInvocationGate} in place.
 */
public class SizeBasedTriggeringPolicy_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // ---------- case 1: with checkIncrement set ----------
        SizeBasedTriggeringPolicy<Object> policyWithInc = new SizeBasedTriggeringPolicy<>();

        // Use reflection to set the private field 'checkIncrement' (type Duration)
        Field incField = SizeBasedTriggeringPolicy.class.getDeclaredField("checkIncrement");
        incField.setAccessible(true);
        // Duration expects a value in milliseconds; we use 123 ms for the test
        incField.set(policyWithInc, new Duration(123L));

        // invoke start()
        policyWithInc.start();

        // retrieve the private 'invocationGate' field
        Field gateField = SizeBasedTriggeringPolicy.class.getDeclaredField("invocationGate");
        gateField.setAccessible(true);
        InvocationGate gate = (InvocationGate) gateField.get(policyWithInc);

        // it must be a SimpleInvocationGate with the same increment
        assertThat(gate, instanceOf(SimpleInvocationGate.class));

        // verify the increment stored inside SimpleInvocationGate
        Field simpleIncField = SimpleInvocationGate.class.getDeclaredField("checkIncrement");
        simpleIncField.setAccessible(true);
        long storedInc = (Long) simpleIncField.get(gate);
        assertEquals(123L, storedInc);

        // ---------- case 2: without checkIncrement ----------
        SizeBasedTriggeringPolicy<Object> policyDefault = new SizeBasedTriggeringPolicy<>();
        // ensure the field is null (default)
        incField.set(policyDefault, null);

        policyDefault.start();

        InvocationGate defaultGate = (InvocationGate) gateField.get(policyDefault);
        assertThat(defaultGate, instanceOf(DefaultInvocationGate.class));
    }
}
