package ch.qos.logback.core.rolling;

import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#isTriggeringEvent(File, Object)}.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_isTriggeringEvent_2_SBTest {

    /**
     * A thin subclass that lets us control the current time returned by {@code getCurrentTime()}.
     */
    private static class TestPolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {
        private long forcedCurrentTime;

        public void setCurrentTime(long millis) {
            this.forcedCurrentTime = millis;
        }

        @Override
        public long getCurrentTime() {
            return forcedCurrentTime;
        }
    }

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a policy instance with a controllable clock
        // -----------------------------------------------------------------
        TestPolicy policy = new TestPolicy();

        // Mock the TimeBasedRollingPolicy and its FileNamePattern so that
        // the true‑branch of isTriggeringEvent does not NPE.
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = Mockito.mock(TimeBasedRollingPolicy.class);
        FileNamePattern mockPattern = Mockito.mock(FileNamePattern.class);
        Mockito.when(mockTbrp.getFileNamePattern()).thenReturn(mockPattern);
        Mockito.when(mockPattern.convert(Mockito.any(Instant.class))).thenReturn("rolled.log");

        // Inject the mock into the policy (field is protected)
        Field tbrpField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("tbrp");
        tbrpField.setAccessible(true);
        tbrpField.set(policy, mockTbrp);

        // -----------------------------------------------------------------
        // 1) Verify the false case: current time < next check → returns false
        // -----------------------------------------------------------------
        // Set the atomic next‑check to a future instant (e.g. 5 000 ms)
        Field atomicNextCheckField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("atomicNextCheck");
        atomicNextCheckField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicLong atomicNextCheck = (AtomicLong) atomicNextCheckField.get(policy);
        atomicNextCheck.set(5_000L);

        // Current time is earlier than the next check
        policy.setCurrentTime(2_000L);

        boolean resultFalse = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertFalse("Expected isTriggeringEvent to return false when current time is before next check",
                resultFalse);

        // -----------------------------------------------------------------
        // 2) Verify the true case: current time >= next check → returns true
        // -----------------------------------------------------------------
        // Set next‑check to a past instant so the condition is satisfied
        atomicNextCheck.set(1_000L);
        policy.setCurrentTime(2_000L); // now >= next check

        boolean resultTrue = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertTrue("Expected isTriggeringEvent to return true when current time reaches next check",
                resultTrue);

        // The policy should have updated its internal state:
        // - a new next‑check value (greater than the current time)
        // - elapsedPeriodsFileName should be set to the value returned by the mock pattern
        long newNextCheck = atomicNextCheck.get();
        assertThat("Next check should have been recomputed to a value > current time",
                newNextCheck, Matchers.greaterThan(2_000L));

        Field elapsedFileNameField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("elapsedPeriodsFileName");
        elapsedFileNameField.setAccessible(true);
        String elapsedFileName = (String) elapsedFileNameField.get(policy);
        assertEquals("rolled.log", elapsedFileName);
    }
}
