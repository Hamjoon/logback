package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_computeNextCheck_4_SBTest {

    /**
     * Minimal concrete subclass that only supplies the abstract members required by
     * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.  The implementation of those
     * members is irrelevant for the test of {@code computeNextCheck}.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        DummyPolicy(RollingCalendar rc) {
            this.rc = rc; // protected field from the base class
        }

        // ----------------------------------------------------------------------
        // RollingPolicy abstract methods (dummy implementations)
        // ----------------------------------------------------------------------
        @Override
        public String getCurrentPeriodsFileNamePattern() { return null; }

        @Override
        public String getCurrentPeriodsFileName() { return null; }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() { return null; }

        @Override
        public String getCurrentPeriodsFileNamePatternWithoutCompressionSuffix() { return null; }

        @Override
        public String getActiveFileName() { return null; }

        @Override
        public ArchiveRemover getArchiveRemover() { return null; }

        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        @Override
        public boolean isStarted() { return true; }

        // ----------------------------------------------------------------------
        // TriggeringPolicy abstract method (dummy implementation)
        // ----------------------------------------------------------------------
        @Override
        public boolean isTriggeringEvent(Object event) { return false; }
    }

    @Test
    public void testComputeNextCheck() {
        // GIVEN a known timestamp and a mocked RollingCalendar that returns a predictable next date
        long timestamp = 1_609_459_200_000L; // 2021‑01‑01T00:00:00Z
        Instant inputInstant = Instant.ofEpochMilli(timestamp);
        Instant nextInstant = Instant.ofEpochMilli(timestamp + 86_400_000L); // +1 day

        RollingCalendar mockCalendar = mock(RollingCalendar.class);
        when(mockCalendar.getNextTriggeringDate(eq(inputInstant))).thenReturn(nextInstant);

        DummyPolicy policy = new DummyPolicy(mockCalendar);

        // WHEN computeNextCheck is invoked
        long actual = policy.computeNextCheck(timestamp);

        // THEN the result should be the epoch milli of the Instant supplied by the calendar
        assertEquals(nextInstant.toEpochMilli(), actual);

        // AND the calendar must have been asked for the next triggering date with the correct argument
        ArgumentCaptor<Instant> captor = ArgumentCaptor.forClass(Instant.class);
        verify(mockCalendar, times(1)).getNextTriggeringDate(captor.capture());
        assertEquals(inputInstant, captor.getValue());
    }
}
