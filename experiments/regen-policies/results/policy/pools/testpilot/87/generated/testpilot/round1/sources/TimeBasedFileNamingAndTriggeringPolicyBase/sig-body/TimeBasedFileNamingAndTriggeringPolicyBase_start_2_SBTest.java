package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Locale;

/**
 * Tests the {@code start()} method of {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_start_2_SBTest {

    /**
     * Minimal concrete implementation of the abstract base class so that we can invoke {@code start()}.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        private long dateInCurrentPeriodValue;

        @Override
        public void setFileNamePattern(FileNamePattern fileNamePattern) {
            this.fileNamePattern = fileNamePattern;
        }

        @Override
        public void setParentsRawFileProperty(String s) {
            this.parentsRawFileProperty = s;
        }

        @Override
        protected long getCurrentTime() {
            // Use the real system time – the test will compare against it.
            return System.currentTimeMillis();
        }

        @Override
        protected void setDateInCurrentPeriod(long timestamp) {
            // Store the value for later verification and also let the superclass keep its copy.
            this.dateInCurrentPeriodValue = timestamp;
            super.setDateInCurrentPeriod(timestamp);
        }

        @Override
        protected long computeNextCheck(long timestamp) {
            // For the purpose of the test we simply add one day (24 h) to the timestamp.
            return timestamp + 86_400_000L; // 24 * 60 * 60 * 1000
        }

        public long getDateInCurrentPeriodValue() {
            return dateInCurrentPeriodValue;
        }

        public long getAtomicNextCheck() {
            return this.atomicNextCheck.get();
        }

        public RollingCalendar getRollingCalendar() {
            return this.rc;
        }
    }

    @Test
    public void testStart() {
        // ------------------------------------------------------------
        // Arrange – create a valid FileNamePattern containing a date token
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        // pattern with a valid date token; the concrete pattern does not matter for the test
        FileNamePattern fileNamePattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", context);

        TestPolicy policy = new TestPolicy();
        policy.setContext(context);
        policy.setFileNamePattern(fileNamePattern);
        // No parentsRawFileProperty – we want the simple path where the policy uses the current time

        // ------------------------------------------------------------
        // Act – start the policy
        // ------------------------------------------------------------
        policy.start();

        // ------------------------------------------------------------
        // Assert – no errors were reported
        // ------------------------------------------------------------
        assertEquals("Policy should be error‑free after start()", 0, policy.getErrorCount());

        // ------------------------------------------------------------
        // Assert – a RollingCalendar was created and it is collision‑free
        // ------------------------------------------------------------
        RollingCalendar rc = policy.getRollingCalendar();
        assertNotNull("RollingCalendar should have been instantiated", rc);
        assertTrue("Date pattern must be collision‑free", rc.isCollisionFree());

        // ------------------------------------------------------------
        // Assert – dateInCurrentPeriod was set to a value close to “now”
        // ------------------------------------------------------------
        long now = System.currentTimeMillis();
        long dateInPeriod = policy.getDateInCurrentPeriodValue();
        // Allow a small drift because the test and the policy both call System.currentTimeMillis()
        assertTrue("dateInCurrentPeriod should be within a few seconds of the current time",
                Math.abs(now - dateInPeriod) < 5_000L);

        // ------------------------------------------------------------
        // Assert – atomicNextCheck was computed correctly (now + 1 day)
        // ------------------------------------------------------------
        long expectedNextCheck = dateInPeriod + 86_400_000L;
        assertEquals("atomicNextCheck should be current time + 1 day", expectedNextCheck,
                policy.getAtomicNextCheck());
    }
}
