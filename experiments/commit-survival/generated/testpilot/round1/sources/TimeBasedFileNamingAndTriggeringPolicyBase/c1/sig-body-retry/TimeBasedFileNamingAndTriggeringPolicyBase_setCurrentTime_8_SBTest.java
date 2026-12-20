package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#setCurrentTime(long)}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_setCurrentTime_8_SBTest {

    /**
     * Minimal concrete implementation of the abstract base class so that we can
     * instantiate it and inspect the protected {@code artificialCurrentTime}
     * field.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNamePattern() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNamePatternWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        /**
         * Required by {@link TriggeringPolicy}. For the purpose of this test the
         * implementation can simply return {@code false}.
         */
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }
    }

    @Test
    public void testSetCurrentTime() throws Exception {
        DummyPolicy policy = new DummyPolicy();

        // First value
        long firstTime = 1_623_456_789_012L;
        policy.setCurrentTime(firstTime);

        Field field = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("artificialCurrentTime");
        field.setAccessible(true);
        long storedFirst = (Long) field.get(policy);
        assertEquals("Artificial current time should be set to the first value",
                firstTime, storedFirst);

        // Change to a second value
        long secondTime = 9_876_543_210L;
        policy.setCurrentTime(secondTime);
        long storedSecond = (Long) field.get(policy);
        assertEquals("Artificial current time should be updated to the second value",
                secondTime, storedSecond);
    }
}
