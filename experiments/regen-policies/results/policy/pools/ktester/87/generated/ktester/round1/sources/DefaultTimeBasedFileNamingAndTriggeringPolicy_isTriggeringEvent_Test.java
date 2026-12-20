package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import java.lang.reflect.Field;
import ch.qos.logback.core.rolling.helper.RollingCalendar;

@ExtendWith(MockitoExtension.class)
class DefaultTimeBasedFileNamingAndTriggeringPolicy_isTriggeringEvent_Test {

    private TestPolicy<Object> policy;

    @Mock
    private TimeBasedRollingPolicy<Object> tbrpMock;

    @Mock
    private FileNamePattern fileNamePatternMock;

    private static final File DUMMY_FILE = new File("dummy.log");

    /**
     * A concrete subclass that allows us to inject a deterministic current time and
     * to read/write protected fields for verification.
     */
    private static class TestPolicy<E> extends DefaultTimeBasedFileNamingAndTriggeringPolicy<E> {

        private long forcedCurrentTime;

        void setForcedCurrentTime(long time) {
            this.forcedCurrentTime = time;
        }

        @Override
        public long getCurrentTime() {
            // must be public – same visibility as in the superclass
            return forcedCurrentTime;
        }

        /**
         * Direct access to the protected {@code atomicNextCheck}.
         */
        void setAtomicNextCheck(long value) {
            this.atomicNextCheck.set(value);
        }

        long getAtomicNextCheck() {
            return this.atomicNextCheck.get();
        }

        /**
         * Direct access to the protected {@code dateInCurrentPeriod}.
         */
        void setDateInCurrentPeriod(Instant instant) {
            this.dateInCurrentPeriod = instant;
        }

        Instant getDateInCurrentPeriod() {
            return this.dateInCurrentPeriod;
        }
        // No need to redeclare getElapsedPeriodsFileName(); it is already public in the superclass.
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh policy instance for every test.
        policy = new TestPolicy<>();
        // Wire the mocked TimeBasedRollingPolicy into the policy.
        // The field {@code tbrp} is protected in the superclass, so we can set it directly.
        policy.tbrp = tbrpMock;
        // Inject the FileNamePattern mock via reflection (the accessor does not exist in this Logback version).
        Field patternField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        patternField.setAccessible(true);
        patternField.set(tbrpMock, fileNamePatternMock);
        // Lenient stubbing – the pattern is only used when a triggering event occurs.
        lenient().when(fileNamePatternMock.convert(any(Instant.class))).thenReturn("rolledFileName");
        // Mock a RollingCalendar so that computeNextCheck does not NPE.
        RollingCalendar rcMock = mock(RollingCalendar.class);
        // Return a far‑future instant regardless of the input; this satisfies the test expectations.
        // Use lenient stubbing because some tests (e.g., the non‑triggering case) never invoke this method.
        lenient().when(rcMock.getNextTriggeringDate(any(Instant.class))).thenReturn(Instant.ofEpochMilli(10_000L));
        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(policy, rcMock);
        // Initialise the atomic next‑check to a known value; each test will override it as needed.
        policy.setAtomicNextCheck(0L);
        policy.setDateInCurrentPeriod(Instant.EPOCH);
    }

    @Test
    void whenCurrentTimeIsAfterOrEqualToNextCheck_thenReturnsTrueAndUpdatesState() {
        // Arrange ------------------------------------------------------------
        long initialNextCheck = 1_000L;
        long currentTime = 2_000L;
        policy.setAtomicNextCheck(initialNextCheck);
        policy.setForcedCurrentTime(currentTime);
        policy.setDateInCurrentPeriod(Instant.ofEpochMilli(500L));
        // Act ----------------------------------------------------------------
        boolean result = policy.isTriggeringEvent(DUMMY_FILE, null);
        // Assert -------------------------------------------------------------
        assertTrue(result, "Method should return true when current time >= next check");
        // The next check must have been recomputed to a value greater than the current time.
        assertTrue(policy.getAtomicNextCheck() > currentTime, "atomicNextCheck should be updated to a future timestamp");
        // The elapsed period file name must be set using the mocked pattern.
        assertEquals("rolledFileName", policy.getElapsedPeriodsFileName(), "elapsedPeriodsFileName should be populated with the converted pattern");
        // The date in the current period should now reflect the current time.
        assertEquals(Instant.ofEpochMilli(currentTime), policy.getDateInCurrentPeriod(), "dateInCurrentPeriod must be updated to the current time");
    }

    @Test
    void whenCurrentTimeIsBeforeNextCheck_thenReturnsFalseAndLeavesStateUntouched() {
        // Arrange ------------------------------------------------------------
        long initialNextCheck = 3_000L;
        long currentTime = 2_000L;
        policy.setAtomicNextCheck(initialNextCheck);
        policy.setForcedCurrentTime(currentTime);
        policy.setDateInCurrentPeriod(Instant.ofEpochMilli(1_500L));
        // Act ----------------------------------------------------------------
        boolean result = policy.isTriggeringEvent(DUMMY_FILE, null);
        // Assert -------------------------------------------------------------
        assertFalse(result, "Method should return false when current time < next check");
        // The atomic next‑check must stay unchanged.
        assertEquals(initialNextCheck, policy.getAtomicNextCheck(), "atomicNextCheck must remain unchanged when no triggering occurs");
        // No changes to elapsedPeriodsFileName or dateInCurrentPeriod are expected.
        assertNull(policy.getElapsedPeriodsFileName(), "elapsedPeriodsFileName must stay null when not triggered");
        assertEquals(Instant.ofEpochMilli(1_500L), policy.getDateInCurrentPeriod(), "dateInCurrentPeriod must remain unchanged when not triggered");
    }
}
