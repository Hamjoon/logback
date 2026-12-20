package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.Locale;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.time.DateTimeException;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_computeNextCheck_Test {

    /* --------------------------------------------------------------------- */
    private static final long MILLIS_IN_HOUR = 60 * 60 * 1000L;

    Context context;

    RollingFileAppender<Object> rfa;

    TimeBasedRollingPolicy<Object> tbrp;

    TestPolicy<Object> policy;

    /* --------------------------------------------------------------------- */
    private static class TestPolicy<E> extends DefaultTimeBasedFileNamingAndTriggeringPolicy<E> {

        long computeNextCheckPublic(long ts) {
            return super.computeNextCheck(ts);
        }

        RollingCalendar getRollingCalendar() {
            return this.rc;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // create the core Logback objects
        context = new ContextBase();
        rfa = new RollingFileAppender<>();
        tbrp = new TimeBasedRollingPolicy<>();
        policy = new TestPolicy<>();
        // wire them together exactly as the production code expects
        rfa.setContext(context);
        tbrp.setContext(context);
        policy.setContext(context);
        rfa.setRollingPolicy(tbrp);
        tbrp.setParent(rfa);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(policy);
        policy.setTimeBasedRollingPolicy(tbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        // stop the policy to release any resources (no‑op for this test)
        policy.stop();
        tbrp.stop();
        rfa.stop();
    }

    /**
     * Provides the normal‑behaviour test data.
     *
     * Each argument consists of:
     * <ul>
     *   <li>input timestamp</li>
     *   <li>delta that the stubbed {@link RollingCalendar} will add</li>
     *   <li>expected result (timestamp + delta)</li>
     * </ul>
     */
    private static Stream<Arguments> normalBehaviourProvider() {
        return Stream.of(// typical case: add 1 000 ms
        Arguments.of(1622505600000L, 1_000L, 1622505601000L), // edge of epoch: add one day (86 400 000 ms)
        Arguments.of(0L, 86_400_000L, 86_400_000L), // negative timestamp (pre‑epoch): add 5 000 ms
        Arguments.of(-123_456_789L, 5_000L, -123_451_789L));
    }

    @Test
    void computeNextCheck_hourlyPattern_returnsStartOfNextHour() {
        // pattern that rolls over every hour
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd-HH}.log");
        // creates the RollingCalendar inside the policy
        tbrp.start();
        // also initialises internal state
        policy.start();
        // 2021‑03‑15 10:23:45 UTC
        long startTs = Instant.parse("2021-03-15T10:23:45Z").toEpochMilli();
        // expected: 2021‑03‑15 11:00:00 UTC
        long expected = Instant.parse("2021-03-15T11:00:00Z").toEpochMilli();
        long actual = policy.computeNextCheckPublic(startTs);
        assertEquals(expected, actual, "computeNextCheck should return the start of the next hour");
    }

    @Test
    void computeNextCheck_withTimeZonePattern_respectsZoneOffset() {
        // pattern that rolls over daily, but interpreted in GMT+5
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd, GMT+5}.log");
        tbrp.start();
        policy.start();
        // 2021‑03‑15 22:30:00 UTC  -> in GMT+5 this is 2021‑03‑16 03:30:00 (+5h)
        long startTs = Instant.parse("2021-03-15T22:30:00Z").toEpochMilli();
        // The next day in GMT+5 starts at 2021‑03‑17 00:00:00 GMT+5,
        // which is 2021‑03‑16 19:00:00 UTC.
        long expected = Instant.parse("2021-03-16T19:00:00Z").toEpochMilli();
        long actual = policy.computeNextCheckPublic(startTs);
        assertEquals(expected, actual, "computeNextCheck should honour the time‑zone specified in the pattern");
    }

    @Test
    void computeNextCheck_matchesRollingCalendarDirectCall() {
        // Use a minute‑level pattern to keep numbers easy
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd-HH-mm}.log");
        tbrp.start();
        policy.start();
        // 2022‑01‑01 12:34:56 UTC
        long ts = Instant.parse("2022-01-01T12:34:56Z").toEpochMilli();
        // Compute expected value directly via the RollingCalendar that the policy built
        RollingCalendar rc = policy.getRollingCalendar();
        long expected = rc.getNextTriggeringDate(Instant.ofEpochMilli(ts)).toEpochMilli();
        long actual = policy.computeNextCheckPublic(ts);
        assertEquals(expected, actual, "computeNextCheck must delegate to RollingCalendar#getNextTriggeringDate");
    }

    @ParameterizedTest(name = "[{index}] timestamp={0}, delta={1}")
    @MethodSource("normalBehaviourProvider")
    void computeNextCheck_normalBehaviour_stubbedCalendar(long timestamp, long delta, long expected) throws Exception {
        // Arrange – create a mock RollingCalendar that adds {@code delta}
        RollingCalendar rcMock = mock(RollingCalendar.class);
        Instant stubResult = Instant.ofEpochMilli(timestamp + delta);
        when(rcMock.getNextTriggeringDate(Instant.ofEpochMilli(timestamp))).thenReturn(stubResult);
        // Inject the mock into the policy via reflection (rc is protected)
        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(policy, rcMock);
        // Act
        long actual = policy.computeNextCheckPublic(timestamp);
        // Assert
        assertEquals(expected, actual, "computeNextCheck should delegate to RollingCalendar and return the stubbed value");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void computeNextCheck_nullRollingCalendar_throwsNPE() throws Exception {
        // Arrange – force the internal rc field to null
        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(policy, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> policy.computeNextCheckPublic(1_000L), "When rc is null, computeNextCheck must throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void computeNextCheck_rollingCalendarReturnsNull_throwsNPE() throws Exception {
        // Arrange – mock that returns null
        RollingCalendar rcMock = mock(RollingCalendar.class);
        when(rcMock.getNextTriggeringDate(any(Instant.class))).thenReturn(null);
        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(policy, rcMock);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> policy.computeNextCheckPublic(1_234_567_890L), "If RollingCalendar#getNextTriggeringDate returns null, a NPE should be thrown");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void computeNextCheck_rollingCalendarThrowsRuntimeException_propagates() throws Exception {
        // Arrange – mock that throws IllegalArgumentException
        RollingCalendar rcMock = mock(RollingCalendar.class);
        when(rcMock.getNextTriggeringDate(any(Instant.class))).thenThrow(new IllegalArgumentException("invalid timestamp"));
        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(policy, rcMock);
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> policy.computeNextCheckPublic(987_654_321L));
        assertEquals("invalid timestamp", ex.getMessage(), "Exception from RollingCalendar must propagate unchanged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void computeNextCheck_instantOfEpochMilliThrowsDateTimeException_propagates() throws Exception {
        // Arrange – use a timestamp that is out of the supported range.
        // Long.MAX_VALUE is outside the range of java.time.Instant.
        long outOfRange = Long.MAX_VALUE;
        // Even though the RollingCalendar is not used (the exception occurs earlier),
        // we still set a dummy mock to avoid a secondary NPE.
        RollingCalendar rcMock = mock(RollingCalendar.class);
        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(policy, rcMock);
        // Act & Assert
        assertThrows(DateTimeException.class, () -> policy.computeNextCheckPublic(outOfRange), "Instant.ofEpochMilli should throw DateTimeException for out‑of‑range values");
    }
}
