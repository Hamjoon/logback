package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicyBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.io.File;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getCurrentTime()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentTime_9_SBTest {

    /**
     * Minimal concrete subclass that satisfies the abstract contract of
     * {@link TimeBasedFileNamingAndTriggeringPolicyBase}. The implementation
     * details are irrelevant for the {@code getCurrentTime()} test.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public String getActiveFileName() {
            return null;
        }

        @Override
        public void setParent(ch.qos.logback.core.rolling.RollingFileAppender<?> parent) {
            // no‑op
        }

        @Override
        public void setFileNamePattern(String fileNamePattern) {
            // no‑op
        }

        // The correct signature required by TriggeringPolicy<E>
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            return false;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    @Test
    public void testGetCurrentTime() throws Exception {
        DummyPolicy policy = new DummyPolicy();

        // 1. Default path – artificialCurrentTime is -1, so System.currentTimeMillis() is used.
        long before = System.currentTimeMillis();
        long current = policy.getCurrentTime();
        long after = System.currentTimeMillis();

        assertTrue("Current time should be between the timestamps taken before and after the call",
                current >= before && current <= after);

        // 2. Forced path – set artificialCurrentTime to a known value and verify it is returned.
        long forcedTime = 1_609_459_200_000L; // 2021‑01‑01 00:00:00 UTC
        Field artificialField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("artificialCurrentTime");
        artificialField.setAccessible(true);
        artificialField.setLong(policy, forcedTime);

        long forcedResult = policy.getCurrentTime();
        assertEquals("When artificialCurrentTime is set, getCurrentTime() must return it",
                forcedTime, forcedResult);
    }
}
