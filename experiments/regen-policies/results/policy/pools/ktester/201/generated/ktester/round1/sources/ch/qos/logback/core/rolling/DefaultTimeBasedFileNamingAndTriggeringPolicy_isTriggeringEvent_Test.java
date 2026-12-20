import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;

@ExtendWith(MockitoExtension.class)
class DefaultTimeBasedFileNamingAndTriggeringPolicy_isTriggeringEvent_Test {

    /**
     * The policy under test – a concrete subclass that lets us control time‑related behaviour.
     */
    private TestPolicy policy;

    /**
     * Mock of the rolling policy that the naming policy delegates to.
     */
    @Mock
    private TimeBasedRollingPolicy<Object> mockRollingPolicy;

    /**
     * Mock of the file‑name‑pattern used inside the rolling policy.
     */
    @Mock
    private FileNamePattern mockFileNamePattern;

    /**
     * A thin concrete subclass that overrides the time‑related protected methods
     * so that the test can dictate the “current” time and the “next check” value.
     */
    private static class TestPolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {

        private long forcedCurrentTime;

        private long forcedNextCheck;

        void setForcedCurrentTime(long t) {
            this.forcedCurrentTime = t;
        }

        void setForcedNextCheck(long t) {
            this.forcedNextCheck = t;
        }

        @Override
        public long getCurrentTime() {
            // made public to match the superclass signature
            return forcedCurrentTime;
        }

        @Override
        protected long computeNextCheck(long currentTime) {
            // In the real implementation this would compute the start of the next period.
            // For the test we simply return the value we have forced.
            return forcedNextCheck;
        }
    }

    /**
     * Subclass that forces {@code computeNextCheck} to throw an exception.
     */
    private static class ExceptionPolicy extends TestPolicy {

        @Override
        protected long computeNextCheck(long currentTime) {
            throw new RuntimeException("forced failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete policy and inject the mocked rolling‑policy related objects.
        policy = new TestPolicy();
        // The naming policy expects a non‑null rolling policy with a non‑null
        // file‑name‑pattern (the pattern is used only for its `convert` method).
        setField(policy, "tbrp", mockRollingPolicy);
        // The rolling policy holds a `FileNamePattern` called `fileNamePatternWithoutCompSuffix`.
        // We inject the mock pattern via reflection.
        setField(mockRollingPolicy, "fileNamePatternWithoutCompSuffix", mockFileNamePattern);
        // Start with a known atomicNextCheck and a non‑null dateInCurrentPeriod.
        setField(policy, "atomicNextCheck", new AtomicLong(0L));
        setField(policy, "dateInCurrentPeriod", Instant.EPOCH);
    }

    /**
     * Helper to set a (possibly private) field via reflection.
     */
    private static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper to read a (possibly private) field via reflection.
     */
    private static Object getField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void whenCurrentTimeIsAfterOrEqualToNextCheck_thenReturnsTrueAndUpdatesState() {
        // GIVEN
        long initialNextCheck = 1000L;
        long currentTime = 2000L;
        long expectedNextCheck = 3000L;
        Instant periodInstant = Instant.ofEpochMilli(5000L);
        policy.setForcedCurrentTime(currentTime);
        policy.setForcedNextCheck(expectedNextCheck);
        ((AtomicLong) getField(policy, "atomicNextCheck")).set(initialNextCheck);
        setField(policy, "dateInCurrentPeriod", periodInstant);
        when(mockFileNamePattern.convert(periodInstant)).thenReturn("myLogFile.log");
        // WHEN
        boolean result = policy.isTriggeringEvent(new File("dummy.log"), null);
        // THEN
        assertTrue(result, "isTriggeringEvent should return true when current time >= next check");
        long actualNextCheck = ((AtomicLong) getField(policy, "atomicNextCheck")).get();
        assertEquals(expectedNextCheck, actualNextCheck, "atomicNextCheck should be updated to the value computed for the next period");
        verify(mockFileNamePattern, times(1)).convert(periodInstant);
        String elapsedFileName = (String) getField(policy, "elapsedPeriodsFileName");
        assertEquals("myLogFile.log", elapsedFileName, "elapsedPeriodsFileName must be set to the converted file name");
    }

    @Test
    void whenCurrentTimeIsBeforeNextCheck_thenReturnsFalseAndLeavesStateUntouched() {
        // GIVEN
        long initialNextCheck = 5000L;
        long currentTime = 2000L;
        Instant periodInstant = Instant.ofEpochMilli(1000L);
        policy.setForcedCurrentTime(currentTime);
        // dummy – not used
        policy.setForcedNextCheck(9999L);
        ((AtomicLong) getField(policy, "atomicNextCheck")).set(initialNextCheck);
        setField(policy, "dateInCurrentPeriod", periodInstant);
        // WHEN
        boolean result = policy.isTriggeringEvent(new File("dummy.log"), null);
        // THEN
        assertFalse(result, "isTriggeringEvent should return false when current time < next check");
        long actualNextCheck = ((AtomicLong) getField(policy, "atomicNextCheck")).get();
        assertEquals(initialNextCheck, actualNextCheck, "atomicNextCheck must stay the same when no rollover occurs");
        verifyNoInteractions(mockFileNamePattern);
    }

    @Test
    void whenCurrentTimeIsAfterNextCheck_thenReturnsTrueAndUpdatesState() {
        // GIVEN
        long initialNextCheck = 1000L;
        long currentTime = 2000L;
        long expectedNextCheck = 3000L;
        Instant periodInstant = Instant.ofEpochMilli(5000L);
        policy.setForcedCurrentTime(currentTime);
        policy.setForcedNextCheck(expectedNextCheck);
        ((AtomicLong) getField(policy, "atomicNextCheck")).set(initialNextCheck);
        setField(policy, "dateInCurrentPeriod", periodInstant);
        when(mockFileNamePattern.convert(periodInstant)).thenReturn("myLogFile.log");
        // WHEN
        boolean result = policy.isTriggeringEvent(new File("dummy.log"), null);
        // THEN
        assertTrue(result, "Method should return true when current time >= next check");
        assertEquals(expectedNextCheck, ((AtomicLong) getField(policy, "atomicNextCheck")).get(), "atomicNextCheck must be updated to the value computed for the next period");
        verify(mockFileNamePattern, times(1)).convert(periodInstant);
        assertEquals("myLogFile.log", getField(policy, "elapsedPeriodsFileName"), "elapsedPeriodsFileName must contain the name returned by the pattern");
    }

    @Test
    void whenCurrentTimeIsExactlyEqualToNextCheck_thenReturnsTrueAndUpdatesState() {
        // GIVEN
        long nextCheck = 2000L;
        long currentTime = 2000L;
        long expectedNextCheck = 4000L;
        Instant periodInstant = Instant.ofEpochMilli(7000L);
        policy.setForcedCurrentTime(currentTime);
        policy.setForcedNextCheck(expectedNextCheck);
        ((AtomicLong) getField(policy, "atomicNextCheck")).set(nextCheck);
        setField(policy, "dateInCurrentPeriod", periodInstant);
        when(mockFileNamePattern.convert(periodInstant)).thenReturn("equalCase.log");
        // WHEN
        boolean result = policy.isTriggeringEvent(new File("dummy.log"), null);
        // THEN
        assertTrue(result, "Equality (currentTime == nextCheck) must trigger");
        assertEquals(expectedNextCheck, ((AtomicLong) getField(policy, "atomicNextCheck")).get(), "atomicNextCheck should be updated after triggering");
        verify(mockFileNamePattern, times(1)).convert(periodInstant);
        assertEquals("equalCase.log", getField(policy, "elapsedPeriodsFileName"), "elapsedPeriodsFileName must be set correctly");
    }

    @Test
    void whenDateInCurrentPeriodIsNull_thenThrowNullPointerException() {
        // GIVEN
        long nextCheck = 1000L;
        long currentTime = 2000L;
        policy.setForcedCurrentTime(currentTime);
        policy.setForcedNextCheck(3000L);
        ((AtomicLong) getField(policy, "atomicNextCheck")).set(nextCheck);
        setField(policy, "dateInCurrentPeriod", null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.isTriggeringEvent(new File("dummy.log"), null), "NPE expected because dateInCurrentPeriod is null");
    }

    @Test
    void whenFileNamePatternWithoutCompSuffixIsNull_thenThrowNullPointerException() {
        // GIVEN
        long nextCheck = 1000L;
        long currentTime = 2000L;
        Instant periodInstant = Instant.ofEpochMilli(5000L);
        policy.setForcedCurrentTime(currentTime);
        policy.setForcedNextCheck(3000L);
        ((AtomicLong) getField(policy, "atomicNextCheck")).set(nextCheck);
        setField(policy, "dateInCurrentPeriod", periodInstant);
        setField(mockRollingPolicy, "fileNamePatternWithoutCompSuffix", null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.isTriggeringEvent(new File("dummy.log"), null), "NPE expected because fileNamePatternWithoutCompSuffix is null");
    }

    @Test
    void whenAtomicNextCheckIsNull_thenThrowNullPointerException() {
        // GIVEN
        setField(policy, "atomicNextCheck", null);
        policy.setForcedCurrentTime(2000L);
        setField(policy, "dateInCurrentPeriod", Instant.EPOCH);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.isTriggeringEvent(new File("dummy.log"), null), "NPE expected because atomicNextCheck is null");
    }

    @Test
    void whenComputeNextCheckThrowsRuntimeException_thenExceptionPropagates() {
        // GIVEN
        ExceptionPolicy excPolicy = new ExceptionPolicy();
        setField(excPolicy, "tbrp", mockRollingPolicy);
        setField(mockRollingPolicy, "fileNamePatternWithoutCompSuffix", mockFileNamePattern);
        setField(excPolicy, "atomicNextCheck", new AtomicLong(1000L));
        setField(excPolicy, "dateInCurrentPeriod", Instant.ofEpochMilli(5000L));
        // >= atomicNextCheck
        excPolicy.setForcedCurrentTime(2000L);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> excPolicy.isTriggeringEvent(new File("dummy.log"), null), "RuntimeException from computeNextCheck must propagate");
        assertEquals("forced failure", thrown.getMessage());
        // atomicNextCheck must remain unchanged because the update occurs after computeNextCheck
        assertEquals(1000L, ((AtomicLong) getField(excPolicy, "atomicNextCheck")).get(), "atomicNextCheck should stay unchanged after exception");
    }

    @Test
    void whenFileNamePatternConversionThrowsIllegalArgumentException_thenExceptionPropagates() {
        // GIVEN
        long nextCheck = 1000L;
        long currentTime = 2000L;
        Instant periodInstant = Instant.ofEpochMilli(5000L);
        policy.setForcedCurrentTime(currentTime);
        policy.setForcedNextCheck(3000L);
        ((AtomicLong) getField(policy, "atomicNextCheck")).set(nextCheck);
        setField(policy, "dateInCurrentPeriod", periodInstant);
        when(mockFileNamePattern.convert(periodInstant)).thenThrow(new IllegalArgumentException("bad pattern"));
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> policy.isTriggeringEvent(new File("dummy.log"), null), "IllegalArgumentException from pattern conversion must propagate");
        assertEquals("bad pattern", thrown.getMessage());
        // atomicNextCheck should have been updated before the conversion call
        assertEquals(3000L, ((AtomicLong) getField(policy, "atomicNextCheck")).get(), "atomicNextCheck must be updated even if conversion fails");
    }
}
