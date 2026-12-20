package ch.qos.logback.core.rolling;

import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentMatchers;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#isTriggeringEvent(File, Object)}.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_isTriggeringEvent_2_SBTest {

    /**
     * A testable subclass that lets us control the current time returned by {@code getCurrentTime()}.
     */
    private static class TestablePolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {
        private long forcedCurrentTime;

        @Override
        public long getCurrentTime() {
            return forcedCurrentTime;
        }

        @Override
        public void setCurrentTime(long time) {
            this.forcedCurrentTime = time;
        }

        public void setCurrentTimeForTest(long time) {
            this.forcedCurrentTime = time;
        }
    }

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a policy instance whose current time we can control.
        // -----------------------------------------------------------------
        TestablePolicy policy = new TestablePolicy();
        policy.setCurrentTimeForTest(1_000L); // arbitrary “now”

        // -----------------------------------------------------------------
        // Mock the FileNamePattern used by the rolling policy.
        // -----------------------------------------------------------------
        FileNamePattern fileNamePatternMock = Mockito.mock(FileNamePattern.class);
        Mockito.when(fileNamePatternMock.convert(ArgumentMatchers.any(Instant.class)))
                .thenReturn("rolled.log");

        // -----------------------------------------------------------------
        // Create a real TimeBasedRollingPolicy and inject the mocked pattern.
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        Field patternField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        patternField.setAccessible(true);
        patternField.set(tbrp, fileNamePatternMock);

        // -----------------------------------------------------------------
        // Wire the rolling policy into the naming/triggering policy.
        // -----------------------------------------------------------------
        policy.setTimeBasedRollingPolicy(tbrp);

        // -----------------------------------------------------------------
        // Helper to set the atomicNextCheck field via reflection.
        // -----------------------------------------------------------------
        Field atomicNextCheckField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("atomicNextCheck");
        atomicNextCheckField.setAccessible(true);

        // -----------------------------------------------------------------
        // 1) When current time is *before* the next check → should return false.
        // -----------------------------------------------------------------
        atomicNextCheckField.set(policy, new AtomicLong(2_000L)); // next check in the future
        boolean resultBefore = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertFalse("Expected isTriggeringEvent to return false when current time < next check", resultBefore);
        // No interaction with the file‑name pattern should have happened yet.
        Mockito.verifyNoInteractions(fileNamePatternMock);

        // -----------------------------------------------------------------
        // 2) When current time is *after* (or equal to) the next check → should return true.
        // -----------------------------------------------------------------
        atomicNextCheckField.set(policy, new AtomicLong(500L)); // next check already passed
        policy.setCurrentTimeForTest(1_000L); // keep “now” the same
        boolean resultAfter = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertTrue("Expected isTriggeringEvent to return true when current time >= next check", resultAfter);

        // Verify that the file‑name pattern was used exactly once.
        Mockito.verify(fileNamePatternMock, Mockito.times(1))
                .convert(ArgumentMatchers.any(Instant.class));

        // -----------------------------------------------------------------
        // Verify that the policy recorded the elapsed‑periods file name.
        // -----------------------------------------------------------------
        Field elapsedFileNameField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("elapsedPeriodsFileName");
        elapsedFileNameField.setAccessible(true);
        String elapsedFileName = (String) elapsedFileNameField.get(policy);
        assertEquals("rolled.log", elapsedFileName);
    }
}
