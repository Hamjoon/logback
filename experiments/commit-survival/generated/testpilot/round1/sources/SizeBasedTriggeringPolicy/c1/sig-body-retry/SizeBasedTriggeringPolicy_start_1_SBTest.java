package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * Tests the {@code start()} method of {@link SizeBasedTriggeringPolicy}.
 * The method should initialise an {@link SimpleInvocationGate} when a
 * non‑null {@code checkIncrement} is configured and then mark the policy as started.
 */
public class SizeBasedTriggeringPolicy_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // --------------------------------------------------------------------
        // Arrange: create the policy instance
        // --------------------------------------------------------------------
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // --------------------------------------------------------------------
        // Arrange: set a non‑null checkIncrement.
        // In the Logback version used by the test the field is of type
        // {@link ch.qos.logback.core.util.Duration}, not {@code Long}.
        // --------------------------------------------------------------------
        Field checkIncField = SizeBasedTriggeringPolicy.class.getDeclaredField("checkIncrement");
        checkIncField.setAccessible(true);

        Duration duration = new Duration();               // default ctor
        duration.setDuration(123L);                       // 123 ms
        duration.setUnit(TimeUnit.MILLISECONDS);         // explicit unit
        checkIncField.set(policy, duration);

        // --------------------------------------------------------------------
        // Act: invoke start()
        // --------------------------------------------------------------------
        policy.start();

        // --------------------------------------------------------------------
        // Assert: the policy must be started
        // --------------------------------------------------------------------
        assertTrue("Policy should be started after start()", policy.isStarted());

        // --------------------------------------------------------------------
        // Assert: an InvocationGate of type SimpleInvocationGate must have been
        // created and stored in the private field 'invocationGate'.
        // --------------------------------------------------------------------
        Field gateField = SizeBasedTriggeringPolicy.class.getDeclaredField("invocationGate");
        gateField.setAccessible(true);
        Object gate = gateField.get(policy);
        assertThat("invocationGate should be a SimpleInvocationGate", gate,
                Matchers.instanceOf(SimpleInvocationGate.class));

        // --------------------------------------------------------------------
        // Additionally verify that the SimpleInvocationGate holds the same
        // increment value we supplied.
        // --------------------------------------------------------------------
        Field incField = SimpleInvocationGate.class.getDeclaredField("checkIncrement");
        incField.setAccessible(true);
        Object incValue = incField.get(gate);

        long gateIncrement;
        if (incValue instanceof Duration) {
            // SimpleInvocationGate stores a Duration – extract its numeric value
            Method getDurationMethod = incValue.getClass().getMethod("getDuration");
            gateIncrement = ((Number) getDurationMethod.invoke(incValue)).longValue();
        } else {
            // Fallback for older versions where the field is a primitive long
            gateIncrement = ((Number) incValue).longValue();
        }

        assertEquals("SimpleInvocationGate should be configured with the supplied increment",
                123L, gateIncrement);
    }
}
