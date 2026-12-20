package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Method;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link TimeBasedFileNamingAndTriggeringPolicyBase#computeNextCheck(long)}.
 *
 * <p>The original test failed because the {@code DummyPolicy} did not implement the
 * {@code isTriggeringEvent(File, Object)} method required by the abstract base class,
 * and it also used a custom {@code setPattern} method that never populated the
 * internal state expected by {@code computeNextCheck}.  The fix provides a concrete
 * implementation of the missing method and correctly forwards the pattern to the
 * superclass while storing it for the abstract {@code getCurrentPeriodsFileNamePattern}
 * method.</p>
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_computeNextCheck_4_STest {

    /**
     * Minimal concrete subclass that supplies the abstract methods required by
     * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.  The implementation is
     * deliberately simple – it only stores a file‑name pattern and a reference
     * date.  This is sufficient for exercising {@code computeNextCheck(long)}.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        private String pattern;
        private Date dateInCurrentPeriod = new Date();

        @Override
        public String getCurrentPeriodsFileNamePattern() {
            return pattern;
        }

        @Override
        public Date getCurrentPeriodsDateInCurrentPeriod() {
            return dateInCurrentPeriod;
        }

        /**
         * The base class expects a concrete implementation of this method.
         * For the purpose of this test we never trigger a rollover, so we simply
         * return {@code false}.
         */
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }

        /**
         * Capture the pattern string while still letting the superclass perform
         * its own initialisation (parsing, etc.).
         */
        @Override
        public void setFileNamePattern(String fileNamePattern) {
            super.setFileNamePattern(fileNamePattern);
            this.pattern = fileNamePattern;
        }
    }

    @Test
    public void testComputeNextCheck() throws Exception {
        // Force a deterministic time‑zone to avoid DST surprises.
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone.setDefault(utc);

        // Choose an arbitrary instant: 2023‑03‑15 10:15:30.123 UTC
        Calendar cal = Calendar.getInstance(utc);
        cal.set(2023, Calendar.MARCH, 15, 10, 15, 30);
        cal.set(Calendar.MILLISECOND, 123);
        long now = cal.getTimeInMillis();

        // Expected next check is the start of the following day (midnight UTC)
        Calendar expectedCal = Calendar.getInstance(utc);
        expectedCal.setTimeInMillis(now);
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        expectedCal.add(Calendar.DATE, 1);
        long expectedNext = expectedCal.getTimeInMillis();

        // Set up the dummy policy with a daily pattern.
        DummyPolicy policy = new DummyPolicy();
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.txt"); // daily rollover pattern
        policy.start();

        // Use reflection to call the protected method.
        Method computeNextCheck = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredMethod("computeNextCheck", long.class);
        computeNextCheck.setAccessible(true);
        long actualNext = (Long) computeNextCheck.invoke(policy, now);

        assertEquals("The computed next check should be the start of the next day (UTC).",
                expectedNext, actualNext);
    }
}
