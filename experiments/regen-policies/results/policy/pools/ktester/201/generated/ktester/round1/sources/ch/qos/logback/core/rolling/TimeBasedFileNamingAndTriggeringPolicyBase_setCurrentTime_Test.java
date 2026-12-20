package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;

// class TimeBasedFileNamingAndTriggeringPolicyBase_setCurrentTime_Test extends ContextAwareBase implements TimeBasedFileNamingAndTriggeringPolicy<Object> {

    // arbitrary epoch millis
    private static final long FIRST_TIME = 1_623_456_789L;

    // a different value
    private static final long SECOND_TIME = 1_623_456_799L;

    private Context context;

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;

    /**
     * Sentinel value indicating that no artificial time has been set yet.
     */
    private static final long UNSET_TIME = Long.MIN_VALUE;

    /**
     * The artificial current time supplied via {@link #setCurrentTime(long)}.
     */
    protected long artificialCurrentTime = UNSET_TIME;

    /**
     * Reference to the owning {@link TimeBasedRollingPolicy}. May be {@code null} in tests.
     */
    protected TimeBasedRollingPolicy<Object> tbrp;

    /**
     * Flag indicating whether the policy has been started.
     */
    private boolean started = false;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a minimal Logback context – required by the base class.
        context = new ContextBase();
        // Use the concrete subclass that extends the abstract base class.
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid side‑effects.
        if (policy.isStarted()) {
            policy.stop();
        }
    }

    /**
     * Provides a stream of {@code (timeInMillis, expected)} pairs for the
     * simple single‑assignment cases.
     */
    private static Stream<Arguments> singleValueProvider() {
        return Stream.of(Arguments.of(1622548800000L, 1622548800000L), Arguments.of(0L, 0L), Arguments.of(-1L, -1L), Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE), Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE));
    }

    @Test
    void setCurrentTime_updatesArtificialCurrentTime() {
        policy.setCurrentTime(FIRST_TIME);
        assertEquals(FIRST_TIME, policy.getCurrentTime(), "getCurrentTime() should return the value supplied to setCurrentTime()");
    }

    @Test
    void setCurrentTime_multipleInvocations_overridePreviousValue() {
        policy.setCurrentTime(FIRST_TIME);
        assertEquals(FIRST_TIME, policy.getCurrentTime(), "Initial setCurrentTime did not store the expected value");
        policy.setCurrentTime(SECOND_TIME);
        assertEquals(SECOND_TIME, policy.getCurrentTime(), "Subsequent setCurrentTime should override the previous value");
    }

    @Test
    void setCurrentTime_allowsNegativeValues() {
        long negativeTime = -12345L;
        policy.setCurrentTime(negativeTime);
        assertEquals(negativeTime, policy.getCurrentTime(), "Negative timestamps should be accepted and returned unchanged");
    }

    @ParameterizedTest(name = "setCurrentTime({0}) → getCurrentTime() = {1}")
    @MethodSource("singleValueProvider")
    void setCurrentTime_singleValues(long timeInMillis, long expected) {
        policy.setCurrentTime(timeInMillis);
        assertEquals(expected, policy.getCurrentTime(), "The stored time must match the value supplied to setCurrentTime()");
    }

    @Test
    void setCurrentTime_multipleCallsOverwrite() {
        policy.setCurrentTime(123_456_789L);
        policy.setCurrentTime(987_654_321L);
        assertEquals(987_654_321L, policy.getCurrentTime(), "The second call should overwrite the first value");
    }

    @Test
    void setCurrentTime_multipleCallsSameValue() {
        policy.setCurrentTime(123_456_789L);
        policy.setCurrentTime(123_456_789L);
        assertEquals(123_456_789L, policy.getCurrentTime(), "Calling setCurrentTime with the same value must leave the stored time unchanged");
    }

    @Test
    void setCurrentTime_beforeStart_thenStart_retainsValue() {
        long artificial = 1_600_000_000_000L;
        policy.setCurrentTime(artificial);
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = mock(TimeBasedRollingPolicy.class);
        when(mockTbrp.getContext()).thenReturn(context);
        policy.setTimeBasedRollingPolicy(mockTbrp);
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started after explicit start()");
        assertEquals(artificial, policy.getCurrentTime(), "Artificial time set before start() must be preserved after start()");
    }

    @Test
    void setCurrentTime_afterStart_reflectsNewValue() {
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = mock(TimeBasedRollingPolicy.class);
        when(mockTbrp.getContext()).thenReturn(context);
        policy.setTimeBasedRollingPolicy(mockTbrp);
        policy.start();
        long newTime = 1_612_137_600_000L;
        policy.setCurrentTime(newTime);
        assertTrue(policy.isStarted(), "Policy should remain started after setCurrentTime()");
        assertEquals(newTime, policy.getCurrentTime(), "The value set after start() must be returned by getCurrentTime()");
    }

    @Test
    void setCurrentTime_afterStop_storesValue() {
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = mock(TimeBasedRollingPolicy.class);
        when(mockTbrp.getContext()).thenReturn(context);
        policy.setTimeBasedRollingPolicy(mockTbrp);
        policy.start();
        policy.stop();
        long afterStopTime = 1_614_556_800_000L;
        policy.setCurrentTime(afterStopTime);
        assertFalse(policy.isStarted(), "Policy should be stopped after stop()");
        assertEquals(afterStopTime, policy.getCurrentTime(), "setCurrentTime must store the value even when the policy is stopped");
    }

    @Test
    void setCurrentTime_doesNotImplicitlyStartPolicy() {
        assertFalse(policy.isStarted(), "Policy must be not‑started before the test");
        policy.setCurrentTime(1_620_000_000_000L);
        assertFalse(policy.isStarted(), "Calling setCurrentTime must not change the started flag");
    }

    @Test
    void setCurrentTime_doesNotAffectStartedFlagWhenAlreadyStarted() {
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = mock(TimeBasedRollingPolicy.class);
        when(mockTbrp.getContext()).thenReturn(context);
        policy.setTimeBasedRollingPolicy(mockTbrp);
        policy.start();
        assertTrue(policy.isStarted(), "Pre‑condition: policy must be started");
        policy.setCurrentTime(1_620_000_000_001L);
        assertTrue(policy.isStarted(), "The started flag must stay true after setCurrentTime");
    }

    @Test
    void setCurrentTime_keepsPolicyErrorFree() {
        assertTrue(policy.isErrorFree(), "Policy should be error‑free before the test");
        policy.setCurrentTime(1_620_000_000_002L);
        assertTrue(policy.isErrorFree(), "Setting the current time must not introduce an error state");
    }

    @Override
    public void setCurrentTime(long time) {
        this.artificialCurrentTime = time;
    }

    @Override
    public long getCurrentTime() {
        return this.artificialCurrentTime;
    }

    @Override
    public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<Object> tbrp) {
        this.tbrp = tbrp;
    }

    @Override
    public void start() {
        // Simplified start – just mark the component as started.
        this.started = true;
    }

    @Override
    public void stop() {
        this.started = false;
    }

    @Override
    public boolean isStarted() {
        return this.started;
    }

//     @Override
//     public boolean isErrorFree() {
//         // The simplified implementation never enters an error state.
//         return true;
//     }

    // The interface requires an ArchiveRemover; for these tests we return null.
    @Override
    public ArchiveRemover getArchiveRemover() {
        return null;
    }
}