package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;

import java.lang.reflect.Field;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SizeBasedTriggeringPolicy#start()}.
 *
 * The tests verify that the {@link SizeBasedTriggeringPolicy} creates and
 * manages its {@link InvocationGate} correctly under various conditions.
 */
@ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_start_Test {

    private SizeBasedTriggeringPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        policy = new SizeBasedTriggeringPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid side‑effects
        if (policy.isStarted()) {
            policy.stop();
        }
    }

    /**
     * Helper – provide a few {@link Duration} values for potential parameterised
     * tests (currently unused but kept for completeness).
     */
    private static Stream<Duration> provideDurations() {
        return Stream.of(
                Duration.buildBySeconds(5),                                   // positive duration
                Duration.buildBySeconds(0),                                   // zero duration
                Duration.buildBySeconds(365L * 24 * 60 * 60)                  // large duration (one year)
        );
    }

    /* --------------------------------------------------------------
     *  Helper – extract the private 'duration' field from SimpleInvocationGate
     * -------------------------------------------------------------- */
    private Duration getDurationFromGate(SimpleInvocationGate gate) {
        try {
            Field f = SimpleInvocationGate.class.getDeclaredField("duration");
            f.setAccessible(true);
            return (Duration) f.get(gate);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access duration field of SimpleInvocationGate", e);
            // unreachable
            return null;
        }
    }

    /**
     * When no check increment is supplied, {@code start()} should leave the
     * {@code invocationGate} as the default {@link SimpleInvocationGate}
     * (created with the no‑arg constructor) and the policy must be started.
     */
    @Test
    void start_usesDefaultInvocationGateWhenCheckIncrementIsNull() {
        // GIVEN – a freshly created policy (checkIncrement == null by default)
        // WHEN
        policy.start();
        // THEN
        assertTrue(policy.isStarted(), "Policy should be started");
        // package‑private access
        InvocationGate gate = policy.invocationGate;
        assertNotNull(gate, "InvocationGate must not be null");
        assertTrue(gate instanceof SimpleInvocationGate,
                "InvocationGate should be an instance of SimpleInvocationGate");
        // The default SimpleInvocationGate is created with the no‑arg constructor,
        // which means it holds a null Duration. Verify via reflection.
        SimpleInvocationGate simpleGate = (SimpleInvocationGate) gate;
        Duration inner = getDurationFromGate(simpleGate);
        assertNull(inner, "Default SimpleInvocationGate should have a null Duration");
    }

    /**
     * When a {@link Duration} is supplied via {@code setCheckIncrement},
     * {@code start()} must replace the existing {@code invocationGate} with a
     * new {@link SimpleInvocationGate} that is constructed with that duration.
     */
    @Test
    void start_usesSimpleInvocationGateWithCheckIncrementWhenProvided() {
        // GIVEN
        Duration duration = Duration.buildBySeconds(5);
        policy.setCheckIncrement(duration);
        // should be the default gate (may be null)
        InvocationGate gateBeforeStart = policy.invocationGate;
        // WHEN
        policy.start();
        // THEN
        assertTrue(policy.isStarted(), "Policy should be started");
        InvocationGate gateAfterStart = policy.invocationGate;
        assertNotNull(gateAfterStart, "InvocationGate must not be null after start");
        assertTrue(gateAfterStart instanceof SimpleInvocationGate,
                "InvocationGate after start should be a SimpleInvocationGate");
        // The gate should be a new instance (different from the one created in the constructor)
        assertNotSame(gateBeforeStart, gateAfterStart,
                "A new SimpleInvocationGate should be created when checkIncrement is set");
        // Verify that the gate was constructed with the supplied duration.
        SimpleInvocationGate simpleGate = (SimpleInvocationGate) gateAfterStart;
        try {
            Field durationField = SimpleInvocationGate.class.getDeclaredField("duration");
            durationField.setAccessible(true);
            Object actualDuration = durationField.get(simpleGate);
            assertEquals(duration, actualDuration,
                    "The SimpleInvocationGate should hold the Duration supplied via setCheckIncrement");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify the Duration inside SimpleInvocationGate", e);
        }
    }

    /* --------------------------------------------------------------
     *  3. Idempotent start – calling start() twice must not replace the gate
     * -------------------------------------------------------------- */
    @Test
    void start_idempotentCallDoesNotReplaceInvocationGate() {
        // GIVEN – default state (checkIncrement == null)
        policy.start();
        InvocationGate firstGate = policy.invocationGate;
        // WHEN – call start() a second time without changing checkIncrement
        policy.start();
        InvocationGate secondGate = policy.invocationGate;
        // THEN
        assertTrue(policy.isStarted(), "Policy should remain started after second start");
        assertSame(firstGate, secondGate,
                "Second start() should not replace the existing SimpleInvocationGate");
    }

    /* --------------------------------------------------------------
     *  4. Negative Duration – start() must propagate IllegalArgumentException
     * -------------------------------------------------------------- */
    @Test
    void start_negativeCheckIncrementThrowsIllegalArgumentException() {
        // GIVEN – a negative duration
        Duration negative = Duration.buildBySeconds(-5);
        policy.setCheckIncrement(negative);
        // WHEN / THEN – start() should throw IllegalArgumentException
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> policy.start(),
                "Starting with a negative Duration should throw IllegalArgumentException");
        assertNotNull(ex.getMessage());
        // Policy must not be marked as started
        assertFalse(policy.isStarted(), "Policy should not be started after exception");
    }
}