package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests the {@code start()} method of {@link SizeBasedTriggeringPolicy}.
 * The method should initialise an {@link SimpleInvocationGate} when a
 * non‑null {@code checkIncrement} is configured and then mark the policy as started.
 */
public class SizeBasedTriggeringPolicy_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // Create the policy instance
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // --------------------------------------------------------------------
        // Arrange: set a non‑null checkIncrement (the field is a Long in the
        // actual Logback source).  Use reflection to avoid relying on a public
        // setter that may not exist in the version under test.
        // --------------------------------------------------------------------
        Field checkIncField = SizeBasedTriggeringPolicy.class.getDeclaredField("checkIncrement");
        checkIncField.setAccessible(true);
        checkIncField.set(policy, Long.valueOf(123L));   // any non‑null value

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
        long gateIncrement = incField.getLong(gate);
        assertEquals("SimpleInvocationGate should be configured with the supplied increment",
                123L, gateIncrement);
    }
}
