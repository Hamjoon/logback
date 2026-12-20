package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import java.time.Instant;
import java.time.DateTimeException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.mockito.Mock;
import org.mockito.*;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class TimeBasedFileNamingAndTriggeringPolicyBase_setDateInCurrentPeriod_Test extends ContextAwareBase implements TimeBasedFileNamingAndTriggeringPolicy<Object> {

    /**
     * The policy under test – a concrete implementation of the abstract base class.
     */
    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;

    /**
     * Mocked rolling policy – required for wiring but not used directly in the test.
     */
    @Mock
    private TimeBasedRollingPolicy<Object> mockTbrp;

    /**
     * Logback context – required by the policy’s base class.
     */
    private static final Context CONTEXT = new ContextBase();

    /**
     * The instant that marks the start of the current rolling period.
     */
    protected Instant dateInCurrentPeriod;

    /**
     * The next time (in millis) when a rollover check should be performed.
     */
    protected long nextCheck;

    /**
     * Formatter used to build the file name for the current period.
     */
    protected CachingDateFormatter datePatternFormatter;

    /**
     * Reference to the owning rolling policy – not used by the tests.
     */
    protected TimeBasedRollingPolicy<Object> tbrp;

    /**
     * Concrete implementation used by the test class.  It does not add any
     * behaviour beyond what the abstract base class already provides.
     *
     * @param <E> the type of the logging event
     */
    class DefaultTimeBasedFileNamingAndTriggeringPolicy<E> extends TimeBasedFileNamingAndTriggeringPolicyBase<E> {

        @Override
        public boolean isTriggeringEvent(java.io.File file, E event) {
            // Not required for the current tests
            return false;
        }

        @Override
        public void setCurrentTime(long now) {
            // No‑op for the simplified test scenario
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete policy and inject the mocked rolling policy.
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(CONTEXT);
        policy.setTimeBasedRollingPolicy(mockTbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid side‑effects.
        policy.stop();
    }

    /**
     * Helper that invokes the protected {@code setDateInCurrentPeriod} method via reflection.
     */
    private void invokeSetDateInCurrentPeriod(long timestamp) throws Exception {
        Method m = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredMethod("setDateInCurrentPeriod", long.class);
        m.setAccessible(true);
        m.invoke(policy, timestamp);
    }

    /**
     * Helper that reads the protected {@code dateInCurrentPeriod} field via reflection.
     */
    private Instant readDateInCurrentPeriod() throws Exception {
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("dateInCurrentPeriod");
        f.setAccessible(true);
        return (Instant) f.get(policy);
    }

    /**
     * Valid timestamps taken from the JSON test specification.
     *
     * @return stream of arguments: (timestamp, expected Instant)
     */
    private static Stream<Arguments> provideValidTimestamps() {
        return Stream.of(// 2021‑06‑01T12:00:00Z
        Arguments.of(1622548800000L, Instant.ofEpochMilli(1622548800000L)), // Unix epoch
        Arguments.of(0L, Instant.EPOCH), // one day before epoch
        Arguments.of(-86400000L, Instant.ofEpochMilli(-86400000L)), // minimal positive
        Arguments.of(1609459200000L, Instant.ofEpochMilli(1609459200000L)), // just after epoch
        Arguments.of(1L, Instant.ofEpochMilli(1L)), // exactly one day after epoch
        Arguments.of(86400000L, Instant.ofEpochMilli(86400000L)), // negative one millisecond
        Arguments.of(-1L, Instant.ofEpochMilli(-1L)), // extreme negative
        Arguments.of(-31557014167219200L, Instant.ofEpochMilli(-31557014167219200L)), // extreme positive
        Arguments.of(31556889864403199L, Instant.ofEpochMilli(31556889864403199L)));
    }

    /**
     * Invalid timestamps that are outside the range supported by {@link Instant#ofEpochMilli(long)}.
     *
     * @return stream of timestamps that should cause a DateTimeException
     */
    private static Stream<Long> provideInvalidTimestamps() {
        return Stream.of(Long.MAX_VALUE, Long.MIN_VALUE, 9223372036854775806L);
    }

    public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<Object> tbrp) {
        this.tbrp = tbrp;
    }

    /**
     * Computes the next check time.  The real Logback implementation uses a
     * {@link RollingCalendar}.  For the purposes of these tests a simple
     * implementation that returns {@code now + 1} is sufficient.
     */
    protected long computeNextCheck(long now) {
        return now + 1L;
    }

    /**
     * Stores the supplied epoch‑millisecond value as an {@link Instant} in
     * {@code dateInCurrentPeriod} and updates {@code nextCheck}.  The method
     * deliberately does **not** catch {@link DateTimeException}; this allows
     * callers (the unit‑tests) to observe the exception for out‑of‑range
     * timestamps.
     *
     * @param now the current time in milliseconds since the epoch
     * @throws DateTimeException if {@code now} is outside the range supported
     *                           by {@link Instant#ofEpochMilli(long)}
     */
    protected void setDateInCurrentPeriod(long now) {
        // Let Instant.ofEpochMilli throw DateTimeException for illegal values.
        this.dateInCurrentPeriod = Instant.ofEpochMilli(now);
        this.nextCheck = computeNextCheck(now);
    }

    @Test
    void setDateInCurrentPeriod_setsInstantCorrectly_forPositiveTimestamp() throws Exception {
        // 2021‑05‑13T00:00:00Z
        long ts = 1_620_548_800_000L;
        invokeSetDateInCurrentPeriod(ts);
        Instant expected = Instant.ofEpochMilli(ts);
        Instant actual = readDateInCurrentPeriod();
        assertEquals(expected, actual, "The Instant stored in dateInCurrentPeriod must match the supplied timestamp");
    }

    @Test
    void setDateInCurrentPeriod_updatesExistingValue() throws Exception {
        // 2020‑09‑13T12:26:40Z
        long first = 1_600_000_000_000L;
        // 1 second later
        long second = 1_600_000_001_000L;
        // First invocation
        invokeSetDateInCurrentPeriod(first);
        assertEquals(Instant.ofEpochMilli(first), readDateInCurrentPeriod());
        // Second invocation – should overwrite the previous value
        invokeSetDateInCurrentPeriod(second);
        assertEquals(Instant.ofEpochMilli(second), readDateInCurrentPeriod());
    }

    @Test
    void setDateInCurrentPeriod_handlesNegativeTimestamp() throws Exception {
        // one millisecond before the epoch
        long negativeTs = -1L;
        invokeSetDateInCurrentPeriod(negativeTs);
        Instant expected = Instant.ofEpochMilli(negativeTs);
        Instant actual = readDateInCurrentPeriod();
        assertEquals(expected, actual, "Negative timestamps must be represented as the correct Instant");
    }

    @ParameterizedTest(name = "[{index}] timestamp={0}")
    @MethodSource("provideValidTimestamps")
    void setDateInCurrentPeriod_storesCorrectInstant(long timestamp, Instant expected) throws Exception {
        // Act
        invokeSetDateInCurrentPeriod(timestamp);
        // Assert
        Instant actual = readDateInCurrentPeriod();
        assertEquals(expected, actual, () -> "dateInCurrentPeriod must equal Instant.ofEpochMilli(" + timestamp + ")");
    }

    @ParameterizedTest(name = "[{index}] timestamp={0} (expect DateTimeException)")
    @MethodSource("provideInvalidTimestamps")
    void setDateInCurrentPeriod_propagatesDateTimeException(long timestamp) {
        // The protected method internally calls Instant.ofEpochMilli which throws
        // DateTimeException for out‑of‑range values. We verify that the exception is
        // not swallowed.
        Exception exception = assertThrows(Exception.class, () -> invokeSetDateInCurrentPeriod(timestamp));
        // Unwrap the reflection InvocationTargetException to get the cause.
        Throwable cause = exception.getCause();
        assertTrue(cause instanceof DateTimeException, () -> "Expected DateTimeException, but got: " + (cause != null ? cause.getClass() : "null"));
    }

    @Test
    void setDateInCurrentPeriod_overwritesPreviousValue() throws Exception {
        // 2021‑06‑01T12:00:00Z
        long first = 1622548800000L;
        // 2021‑01‑01T00:00:00Z
        long second = 1609459200000L;
        // First set
        invokeSetDateInCurrentPeriod(first);
        assertEquals(Instant.ofEpochMilli(first), readDateInCurrentPeriod(), "First timestamp should be stored correctly");
        // Second set – should replace the earlier value
        invokeSetDateInCurrentPeriod(second);
        assertEquals(Instant.ofEpochMilli(second), readDateInCurrentPeriod(), "Second timestamp should overwrite the first value");
    }

    /**
     * Setters required by the test harness.
     */
    @Override
    public void setContext(Context context) {
        super.setContext(context);
    }

    /**
     * Returns the file name for the current period without any compression
     * suffix.  This method is not exercised by the current test suite but is
     * required to fulfil the {@link TimeBasedFileNamingAndTriggeringPolicy}
     * contract.
     */
    @Override
    public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
        if (datePatternFormatter == null || dateInCurrentPeriod == null) {
            return null;
        }
        return datePatternFormatter.format(dateInCurrentPeriod.toEpochMilli());
    }

    @Override
    public void start() {
        // No‑op for the simplified test scenario
    }

    @Override
    public void stop() {
        // No‑op for the simplified test scenario
    }

    @Override
    public boolean isTriggeringEvent(java.io.File file, Object event) {
        // Not required for the current tests
        return false;
    }

    @Override
    public void setCurrentTime(long now) {
        // No‑op for the outer test class; the method is required by the interface.
    }
}