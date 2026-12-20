package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Assertions;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy;
import java.util.stream.Stream;
import java.io.File;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_setCurrentTime_Test extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

    /* --------------------------------------------------------------------- *
     *  Test fixtures                                                       *
     * --------------------------------------------------------------------- */
    private ch.qos.logback.core.Context context;

    private RollingFileAppender<Object> rfa;

    private TimeBasedRollingPolicy<Object> tbrp;

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> fnatp;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context and the objects required to wire the policy.
        context = new ContextBase();
        rfa = new RollingFileAppender<>();
        rfa.setContext(context);
        tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        fnatp = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        fnatp.setContext(context);
        // Wire the objects exactly as the production code expects.
        rfa.setRollingPolicy(tbrp);
        tbrp.setParent(rfa);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);
        fnatp.setTimeBasedRollingPolicy(tbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid side‑effects.
        if (fnatp.isStarted()) {
            fnatp.stop();
        }
    }

    /**
     * Supplies the basic test cases defined in the JSON specification.
     * Each case contains a single {@code setCurrentTime} call and the expected
     * value returned by {@code getCurrentTime()}.
     */
    private static Stream<Arguments> basicSetCurrentTimeProvider() {
        return Stream.of(Arguments.of(1622548800000L, 1622548800000L, "typical positive value"), Arguments.of(0L, 0L, "epoch start"), Arguments.of(-123456L, -123456L, "negative timestamp"));
    }

    @Test
    void setCurrentTimeShouldUpdateArtificialCurrentTime() {
        // GIVEN
        long expected = 1_620_000_000_000L;
        // WHEN
        fnatp.setCurrentTime(expected);
        // THEN
        Assertions.assertEquals(expected, fnatp.getCurrentTime(), "getCurrentTime() must return the value supplied to setCurrentTime()");
    }

    @Test
    void setCurrentTimeWorksBothBeforeAndAfterStart() {
        // GIVEN
        long beforeStart = 1_620_000_000_000L;
        long afterStart = beforeStart + 5_000L;
        // WHEN – before the policy is started
        fnatp.setCurrentTime(beforeStart);
        Assertions.assertEquals(beforeStart, fnatp.getCurrentTime(), "Value set before start() should be returned by getCurrentTime()");
        // Start the policy – this should not reset the artificial time.
        // starts the rolling policy (which also starts the FNATP)
        tbrp.start();
        // explicitly start the naming policy
        fnatp.start();
        // Verify the time is still the one we set before start.
        Assertions.assertEquals(beforeStart, fnatp.getCurrentTime(), "Artificial time must survive the start() call");
        // WHEN – after the policy has been started
        fnatp.setCurrentTime(afterStart);
        // THEN
        Assertions.assertEquals(afterStart, fnatp.getCurrentTime(), "Value set after start() should be reflected by getCurrentTime()");
    }

    @ParameterizedTest(name = "setCurrentTime({0}) → getCurrentTime() == {1} [{2}]")
    @MethodSource("basicSetCurrentTimeProvider")
    void setCurrentTime_BasicAssignments(long inputMillis, long expectedMillis, String description) {
        // GIVEN – a fresh policy (already created in @BeforeEach)
        // WHEN
        fnatp.setCurrentTime(inputMillis);
        // THEN
        Assertions.assertEquals(expectedMillis, fnatp.getCurrentTime(), () -> "After setting time (" + description + "), getCurrentTime() must return the supplied value");
    }

    @Test
    void setCurrentTime_SecondCallOverridesFirst() {
        // GIVEN
        // 2021‑01‑01 00:00:00 UTC
        long first = 1609459200000L;
        // 2021‑02‑01 00:00:00 UTC
        long second = 1612137600000L;
        // WHEN – first call
        fnatp.setCurrentTime(first);
        // THEN – verify first value is stored
        Assertions.assertEquals(first, fnatp.getCurrentTime(), "First call to setCurrentTime should be reflected by getCurrentTime()");
        // WHEN – second call
        fnatp.setCurrentTime(second);
        // THEN – the second value must overwrite the first
        Assertions.assertEquals(second, fnatp.getCurrentTime(), "Second call to setCurrentTime must overwrite the previous value");
    }

    @Test
    void setCurrentTime_DoesNotImplicitlyStartPolicy() {
        // GIVEN – policy has not been started yet
        Assertions.assertFalse(fnatp.isStarted(), "Policy should be not started before the test");
        // WHEN – call setCurrentTime
        fnatp.setCurrentTime(1650000000000L);
        // THEN – the started flag must remain false
        Assertions.assertFalse(fnatp.isStarted(), "Calling setCurrentTime must not change the started state of the policy");
    }

    /**
     * Store the supplied timestamp verbatim, even if it is negative.
     *
     * @param now the artificial current time in milliseconds
     */
    @Override
    public void setCurrentTime(long now) {
        // {@code artificialCurrentTime} is declared {@code protected} in the
        // base class, therefore we can assign to it directly.
        this.artificialCurrentTime = now;
    }

    /**
     * Return the artificial current time that was previously set.
     *
     * @return the value supplied via {@link #setCurrentTime(long)}.
     */
    @Override
    public long getCurrentTime() {
        return this.artificialCurrentTime;
    }

    /**
     * Minimal implementation of the abstract {@code isTriggeringEvent} method.
     * The tests in this class focus solely on {@code setCurrentTime} /
     * {@code getCurrentTime}, so the triggering logic is irrelevant.
     *
     * @param file  the file that would be examined for a triggering event
     * @param event the logging event (unused)
     * @return {@code false} to indicate that no triggering condition is met.
     */
    @Override
    public boolean isTriggeringEvent(File file, Object event) {
        // No triggering logic needed for these unit tests.
        return false;
    }
}
