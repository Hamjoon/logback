package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_start_Test {

    private SizeBasedTriggeringPolicy<Object> policy;

    /**
     * The size of the file at which a rollover should be triggered.
     */
    private FileSize maxFileSize = new FileSize(DEFAULT_MAX_FILE_SIZE);

    /**
     * Optional duration that limits how often the size check is performed.
     */
    private Duration checkIncrement;

    /**
     * The gate that throttles the size‑check invocations.
     */
    InvocationGate invocationGate = new SimpleInvocationGate();

    // 10 MB
    public static final long DEFAULT_MAX_FILE_SIZE = 10 * 1024 * 1024;

    @BeforeEach
    void setupBeforeEach() {
        policy = new SizeBasedTriggeringPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid side‑effects.
        if (policy != null && policy.isStarted()) {
            policy.stop();
        }
        policy = null;
    }

    private static Stream<Arguments> validDurationProvider() {
        return Stream.of(
                arguments(new Duration(0L)),          // ZERO
                arguments(new Duration(1L)),          // 1 ms
                arguments(new Duration(10_000L)),     // 10 seconds
                arguments(new Duration(60_000L)),     // 1 minute
                arguments(new Duration(2 * 60 * 60 * 1000L)) // 2 hours
        );
    }

    public FileSize getMaxFileSize() {
        return maxFileSize;
    }

    public void setMaxFileSize(FileSize maxFileSize) {
        this.maxFileSize = maxFileSize;
    }

    public Duration getCheckIncrement() {
        return checkIncrement;
    }

    public void setCheckIncrement(Duration checkIncrement) {
        this.checkIncrement = checkIncrement;
    }

    @Test
    void start_withoutCheckIncrement_usesDefaultInvocationGate() {
        // Pre‑condition: checkIncrement is null and the default gate is a SimpleInvocationGate
        assertNull(policy.getCheckIncrement(), "checkIncrement should be null by default");
        InvocationGate gateBefore = policy.invocationGate;
        assertTrue(gateBefore instanceof SimpleInvocationGate,
                "Default invocationGate should be a SimpleInvocationGate");
        // Act
        policy.start();
        // Assert life‑cycle started
        assertTrue(policy.isStarted(), "Policy should be started after calling start()");
        // The gate should remain the same instance (no replacement)
        InvocationGate gateAfter = policy.invocationGate;
        assertSame(gateBefore, gateAfter, "When checkIncrement is null the invocationGate must not be replaced");
    }

    @Test
    void start_withCheckIncrement_createsNewInvocationGate() {
        // Arrange: supply a mock Duration so we do not depend on Duration's parsing logic
        Duration mockDuration = mock(Duration.class);
        policy.setCheckIncrement(mockDuration);
        // Capture the gate that exists before start()
        InvocationGate gateBefore = policy.invocationGate;
        assertTrue(gateBefore instanceof SimpleInvocationGate,
                "Initial invocationGate should be a SimpleInvocationGate");
        // Act
        policy.start();
        // Assert life‑cycle started
        assertTrue(policy.isStarted(), "Policy should be started after calling start()");
        // The gate must be replaced with a *different* SimpleInvocationGate instance
        InvocationGate gateAfter = policy.invocationGate;
        assertNotSame(gateBefore, gateAfter, "A new SimpleInvocationGate must be created when checkIncrement is set");
        assertTrue(gateAfter instanceof SimpleInvocationGate,
                "The new invocationGate must be an instance of SimpleInvocationGate");
    }

    @Test
    void start_withZeroDuration_createsSimpleInvocationGate() {
        policy.setCheckIncrement(new Duration(0L));
        InvocationGate before = policy.invocationGate;
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started");
        InvocationGate after = policy.invocationGate;
        assertNotSame(before, after, "Gate must be replaced even for zero duration");
        assertTrue(after instanceof SimpleInvocationGate, "Gate must be a SimpleInvocationGate");
    }

    @Test
    void start_withVeryLargeDuration_createsSimpleInvocationGate() {
        // Use a duration that is close to the maximum long value.
        Duration huge = new Duration(Long.MAX_VALUE);
        policy.setCheckIncrement(huge);
        InvocationGate before = policy.invocationGate;
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started");
        InvocationGate after = policy.invocationGate;
        assertNotSame(before, after, "Gate must be replaced for large duration");
        assertTrue(after instanceof SimpleInvocationGate, "Gate must be a SimpleInvocationGate");
    }

    @Test
    void start_twiceWithNullCheckIncrement_gateRemainsSameInstance() {
        // First start
        policy.start();
        InvocationGate firstGate = policy.invocationGate;
        // Second start – still null checkIncrement
        policy.start();
        InvocationGate secondGate = policy.invocationGate;
        assertSame(firstGate, secondGate,
                "When checkIncrement is null, repeated start() calls must keep the same gate");
    }

    @Test
    void start_twiceWithNonNullCheckIncrement_createsNewGateEachTime() {
        // 5 seconds
        policy.setCheckIncrement(new Duration(5_000L));
        // First start
        policy.start();
        InvocationGate firstGate = policy.invocationGate;
        // Second start – should replace again
        policy.start();
        InvocationGate secondGate = policy.invocationGate;
        assertNotSame(firstGate, secondGate,
                "Each start() call with a non‑null checkIncrement must create a fresh gate");
        assertTrue(firstGate instanceof SimpleInvocationGate);
        assertTrue(secondGate instanceof SimpleInvocationGate);
    }

    @Test
    void start_delegatesToSuper_andKeepsDefaultMaxFileSize() {
        // Ensure default maxFileSize is present
        assertNotNull(policy.getMaxFileSize(), "Default maxFileSize should not be null");
        long defaultSize = SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE;
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started");
        assertEquals(defaultSize, policy.getMaxFileSize().getSize(),
                "maxFileSize must retain its default value after start()");
    }

    @Test
    void start_withNegativeDuration_throwsIllegalArgumentException() {
        // Negative duration – SimpleInvocationGate is expected to reject it.
        Duration negative = new Duration(-1L);
        policy.setCheckIncrement(negative);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, policy::start,
                "Negative duration should cause IllegalArgumentException");
        assertNotNull(thrown.getMessage());
    }

    @Test
    void start_withNullMaxFileSize_throwsExceptionFromSuperStart() {
        // Directly set the field to null (package‑private access)
        policy.setMaxFileSize(null);
        // The exact exception type depends on TriggeringPolicyBase implementation.
        // We accept either NPE or IllegalStateException.
        Exception thrown = assertThrows(Exception.class, policy::start,
                "Null maxFileSize should cause an exception during super.start()");
        assertTrue(thrown instanceof NullPointerException || thrown instanceof IllegalStateException,
                "Expected NullPointerException or IllegalStateException, got: " + thrown);
    }

    @Test
    void start_withOverflowingSecondsDuration_throwsIllegalArgumentException() {
        // Duration that would overflow internal nanosecond representation.
        long overflowMillis = Long.MAX_VALUE / 1000L * 1000L;
        Duration overflow = new Duration(overflowMillis);
        policy.setCheckIncrement(overflow);
        assertThrows(IllegalArgumentException.class, policy::start,
                "Overflowing duration should cause IllegalArgumentException");
    }

    @Test
    void start_withOverflowingNanosDuration_throwsIllegalArgumentException() {
        // Simulate overflow when converting milliseconds to nanoseconds.
        long overflowMillis = Long.MAX_VALUE / 1_000_000L * 1_000_000L;
        Duration overflow = new Duration(overflowMillis);
        policy.setCheckIncrement(overflow);
        assertThrows(IllegalArgumentException.class, policy::start,
                "Overflowing nanos duration should cause IllegalArgumentException");
    }

    @ParameterizedTest(name = "[{index}] checkIncrement={0}")
    @MethodSource("validDurationProvider")
    void start_withVariousDurations_createsNewSimpleInvocationGate(Duration duration) {
        policy.setCheckIncrement(duration);
        InvocationGate before = policy.invocationGate;
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started");
        InvocationGate after = policy.invocationGate;
        assertNotSame(before, after, "Gate must be replaced for duration: " + duration);
        assertTrue(after instanceof SimpleInvocationGate, "Resulting gate must be a SimpleInvocationGate");
    }
}