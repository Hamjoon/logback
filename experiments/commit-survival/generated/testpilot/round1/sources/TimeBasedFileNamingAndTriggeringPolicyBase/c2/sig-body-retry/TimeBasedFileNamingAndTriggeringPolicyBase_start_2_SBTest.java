package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.File;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

/**
 * Tests the {@code start()} method of {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 * The test covers the normal start path (valid date token) and the error path
 * (missing date token) in a single {@code @Test} method as required.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_start_2_SBTest {

    /**
     * Minimal concrete implementation of the abstract base class.
     */
    private static class TestPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {

        /** expose the protected fields for assertions */
        long getDateInCurrentPeriod() {
            // In recent Logback versions the field is an {@link Instant}
            Instant instant = this.dateInCurrentPeriod;
            return instant != null ? instant.toEpochMilli() : -1L;
        }

        long getNextCheck() {
            AtomicLong atomic = this.atomicNextCheck;
            return atomic != null ? atomic.get() : -1L;
        }

        // -----------------------------------------------------------------
        // Abstract/required methods – simple deterministic implementations
        // -----------------------------------------------------------------
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            // not needed for this test
            return false;
        }

        @Override
        public long getCurrentTime() {
            // deterministic timestamp for the test
            return 0L;
        }

        @Override
        protected long computeNextCheck(long timestamp) {
            // simple “next check” logic – 1 second after the supplied timestamp
            return timestamp + 1000L;
        }
    }

    @Test
    public void testStart() {
        // --------------------------------------------------------------
        // 1. Normal start – a pattern that contains a valid date token
        // --------------------------------------------------------------
        ContextBase context = new ContextBase();

        // configure a real TimeBasedRollingPolicy with a proper pattern
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.txt"); // contains a date token

        // create the concrete policy and wire it to the rolling policy
        TestPolicy policy = new TestPolicy();
        policy.setContext(context);
        policy.setTimeBasedRollingPolicy(tbrp);

        // invoke start()
        policy.start();

        // the policy should have set the next check to timestamp+1000 (i.e. 1000)
        assertEquals("Next check should be 1000 ms after the deterministic timestamp",
                1000L, policy.getNextCheck());

        // dateInCurrentPeriod should have been initialised (it will be 0 for epoch)
        assertEquals("Date in current period should match the deterministic timestamp",
                0L, policy.getDateInCurrentPeriod());

        // --------------------------------------------------------------
        // 2. Error start – a pattern without a date token must throw
        // --------------------------------------------------------------
        TimeBasedRollingPolicy<Object> badTbrp = new TimeBasedRollingPolicy<>();
        badTbrp.setContext(context);
        badTbrp.setFileNamePattern("log.txt"); // no date token

        TestPolicy badPolicy = new TestPolicy();
        badPolicy.setContext(context);
        badPolicy.setTimeBasedRollingPolicy(badTbrp);

        try {
            badPolicy.start();
            fail("Expected IllegalStateException because the pattern lacks a date token");
        } catch (IllegalStateException ise) {
            // expected – verify the message mentions the missing DateToken
            assertTrue("Exception message should mention DateToken",
                    ise.getMessage().contains("DateToken"));
        }
    }
}
