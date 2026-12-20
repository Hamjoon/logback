package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * Tests for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getCurrentPeriodsFileNameWithoutCompressionSuffix()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentPeriodsFileNameWithoutCompressionSuffix_6_SBTest {

    /**
     * Minimal concrete subclass that allows us to set the protected state required for the test.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            // not used in this test
            return null;
        }

        // Required abstract method from TriggeringPolicy
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // Not needed for this test – always return false
            return false;
        }
    }

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() throws Exception {
        // Arrange: create policy and configure it with a pattern that includes a compression suffix
        TestPolicy policy = new TestPolicy();

        // The public API for setting the pattern may be protected in some versions,
        // therefore we try to invoke it via reflection. If it does not exist,
        // we fall back to setting the underlying private field directly.
        String pattern = "logs/app-%d{yyyy-MM-dd}.log.gz";
        try {
            Method setPattern = TimeBasedFileNamingAndTriggeringPolicyBase.class
                    .getMethod("setFileNamePattern", String.class);
            setPattern.invoke(policy, pattern);
        } catch (NoSuchMethodException e) {
            // Fallback: set the private field that stores the pattern string
            Field patternStrField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                    .getDeclaredField("fileNamePatternStr");
            patternStrField.setAccessible(true);
            patternStrField.set(policy, pattern);
        }

        // Set a deterministic date (2023‑01‑15)
        Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        Date fixedDate = cal.getTime();

        // The field dateInCurrentPeriod is protected; set it via reflection
        Field dateField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("dateInCurrentPeriod");
        dateField.setAccessible(true);
        dateField.set(policy, fixedDate);

        // Act: obtain the file name without the compression suffix
        String actual = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();

        // Assert: the result should be the pattern without ".gz" applied to the date
        String expected = "logs/app-2023-01-15.log";
        assertEquals("The generated file name without compression suffix is incorrect.", expected, actual);
    }
}
