/*
 * JUnit 4 test cases for {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 *
 * The tests cover all public methods, basic functionality, and identified edge cases.
 * No external mocking frameworks are used; only real objects from the provided API
 * are instantiated.  Where necessary a concrete subclass of the abstract base class
 * is created to allow instantiation.
 */

package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBaseTest {

    /**
     * Concrete subclass that implements the abstract {@code isTriggeringEvent}
     * method.  It also exposes the protected {@code withErrors} and {@code isErrorFree}
     * methods so that they can be exercised in tests.
     */
    private static class ConcretePolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            return false;
        }

        // expose protected helpers for testing
        public void exposeWithErrors() {
            withErrors();
        }

        public boolean exposeIsErrorFree() {
            return isErrorFree();
        }

        // expose protected setter for dateInCurrentPeriod to allow verification
        public Instant exposeGetDateInCurrentPeriod() {
            return dateInCurrentPeriod;
        }

        public void exposeSetDateInCurrentPeriod(long ts) {
            setDateInCurrentPeriod(ts);
        }

        // expose the protected RollingCalendar (rc) for manipulation in tests
        public RollingCalendar exposeGetRollingCalendar() {
            return rc;
        }

        public void exposeSetRollingCalendar(RollingCalendar calendar) {
            this.rc = calendar;
        }

        // expose the atomicNextCheck for verification
        public AtomicLong exposeAtomicNextCheck() {
            return atomicNextCheck;
        }
    }

    /**
     * Helper subclass of {@link TimeBasedRollingPolicy} that does not initialise
     * any of the complex internal structures.  It is sufficient for the tests
     * that only need a non‑null instance of {@code TimeBasedRollingPolicy}.
     */
    private static class SimpleRollingPolicy<E> extends TimeBasedRollingPolicy<E> {
        // No additional behaviour – we rely only on the fact that the instance exists.
    }

    // -------------------------------------------------------------------------
    // 1.  Public method signatures (extracted for documentation purposes)
    // -------------------------------------------------------------------------
    // public boolean isStarted()
    // public void start()
    // public void stop()
    // public long computeNextCheck(long timestamp)
    // public String getElapsedPeriodsFileName()
    // public String getCurrentPeriodsFileNameWithoutCompressionSuffix()
    // public void setCurrentTime(long timeInMillis)
    // public long getCurrentTime()
    // public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<E> _tbrp)
    // public ArchiveRemover getArchiveRemover()

    // -------------------------------------------------------------------------
    // 2.  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testIsStartedInitiallyFalse() {
        ConcretePolicy policy = new ConcretePolicy();
        assertFalse("Policy should not be started before start() is called", policy.isStarted());
    }

    @Test
    public void testStopSetsStartedFalse() {
        ConcretePolicy policy = new ConcretePolicy();
        // simulate a started state
        policy.started = true;
        policy.stop();
        assertFalse("Policy should be stopped after stop()", policy.isStarted());
    }

    @Test
    public void testSetAndGetCurrentTime_ArtificialTime() {
        ConcretePolicy policy = new ConcretePolicy();
        long forcedTime = 1_600_000_000_000L; // some fixed epoch millis
        policy.setCurrentTime(forcedTime);
        assertEquals("getCurrentTime() must return the artificial time that was set",
                forcedTime, policy.getCurrentTime());
    }

    @Test
    public void testGetCurrentTime_UsesSystemTimeWhenNoArtificialTime() {
        ConcretePolicy policy = new ConcretePolicy();
        // Ensure artificial time is cleared
        policy.artificialCurrentTime = -1;
        long before = System.currentTimeMillis();
        long now = policy.getCurrentTime();
        long after = System.currentTimeMillis();
        // The returned time must be within the range of before..after
        assertTrue("Returned time should be between the two system timestamps",
                now >= before && now <= after);
    }

    @Test
    public void testSetTimeBasedRollingPolicyAssignsPolicy() {
        ConcretePolicy policy = new ConcretePolicy();
        SimpleRollingPolicy<Object> rollingPolicy = new SimpleRollingPolicy<>();
        policy.setTimeBasedRollingPolicy(rollingPolicy);
        assertSame("The rolling policy set via setTimeBasedRollingPolicy must be stored",
                rollingPolicy, policy.tbrp);
    }

    @Test
    public void testGetArchiveRemoverReturnsNullWhenNotSet() {
        ConcretePolicy policy = new ConcretePolicy();
        assertNull("ArchiveRemover should be null before any assignment", policy.getArchiveRemover());
    }

    @Test
    public void testGetElapsedPeriodsFileNameReturnsNullInitially() {
        ConcretePolicy policy = new ConcretePolicy();
        assertNull("elapsedPeriodsFileName is null before start()", policy.getElapsedPeriodsFileName());
    }

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix_NullPolicy() {
        ConcretePolicy policy = new ConcretePolicy();
        // tbrp is null by default – the method should throw NPE
        try {
            policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();
            fail("Expected NullPointerException because tbrp is null");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testComputeNextCheck_NullRollingCalendar() {
        ConcretePolicy policy = new ConcretePolicy();
        // rc is null until start() is called – invoking computeNextCheck should NPE
        try {
            policy.computeNextCheck(0L);
            fail("Expected NullPointerException because rc (RollingCalendar) is null");
        } catch (NullPointerException e) {
            // expected
        }
    }

    // -------------------------------------------------------------------------
    // 3.  Edge‑case and exception handling tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testStartThrowsNullPointerExceptionWhenTbrpNotSet() {
        ConcretePolicy policy = new ConcretePolicy();
        // tbrp is null – start() will attempt to dereference it and throw NPE
        policy.start();
    }

    @Test
    public void testWithErrorsFlagBehaviour() {
        ConcretePolicy policy = new ConcretePolicy();
        // By default the policy is error‑free
        assertTrue("Policy should be error‑free initially", policy.exposeIsErrorFree());

        // Invoke the protected withErrors() method via the exposed wrapper
        policy.exposeWithErrors();

        assertFalse("Policy should report not error‑free after withErrors()",
                policy.exposeIsErrorFree());
    }

    @Test
    public void testSetDateInCurrentPeriodStoresInstantCorrectly() {
        ConcretePolicy policy = new ConcretePolicy();
        long ts = 1_600_000_000_123L; // arbitrary epoch millis
        policy.exposeSetDateInCurrentPeriod(ts);
        Instant stored = policy.exposeGetDateInCurrentPeriod();
        assertNotNull("dateInCurrentPeriod should not be null after setting", stored);
        assertEquals("Stored Instant must match the supplied timestamp",
                ts, stored.toEpochMilli());
    }

    @Test
    public void testAtomicNextCheckIsUpdatedDuringStartWhenFileNamePatternIsInvalid() {
        // This test verifies that even when start() fails early (because tbrp is null)
        // the atomicNextCheck field remains at its default value (0).
        ConcretePolicy policy = new ConcretePolicy();
        try {
            policy.start();
            fail("Expected NullPointerException due to missing tbrp");
        } catch (NullPointerException ignored) {
            // Expected – we only care about the state of atomicNextCheck
        }
        assertEquals("atomicNextCheck should stay at initial value 0 after failed start",
                0L, policy.exposeAtomicNextCheck().get());
    }

    // -------------------------------------------------------------------------
    // 4.  Additional sanity checks for getters/setters
    // -------------------------------------------------------------------------

    @Test
    public void testGetElapsedPeriodsFileNameAfterManualAssignment() {
        ConcretePolicy policy = new ConcretePolicy();
        String dummyName = "dummy.log";
        policy.elapsedPeriodsFileName = dummyName;
        assertEquals("Getter should return the value assigned to elapsedPeriodsFileName",
                dummyName, policy.getElapsedPeriodsFileName());
    }

    @Test
    public void testSetCurrentTimeAcceptsNegativeValues() {
        ConcretePolicy policy = new ConcretePolicy();
        long negativeTime = -123456L;
        policy.setCurrentTime(negativeTime);
        assertEquals("Negative artificial time must be stored unchanged",
                negativeTime, policy.getCurrentTime());
    }
}
