package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBaseTest {

    /**
     * Minimal concrete subclass that allows us to instantiate the abstract
     * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.  No additional behaviour
     * is required for the tests – we only need a concrete class so that we can
     * call the public API.
     */
    private static class ConcretePolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        // No extra implementation – all behaviour is inherited.
    }

    /**
     * Helper that injects a value into a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Helper that reads a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /* ---------------------------------------------------------------------- */
    /* 1.  isStarted() – default value                                        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIsStarted_DefaultIsFalse() {
        ConcretePolicy policy = new ConcretePolicy();
        assertFalse("Policy should not be started after construction", policy.isStarted());
    }

    /* ---------------------------------------------------------------------- */
    /* 2.  setCurrentTime() / getCurrentTime() – normal usage                */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testSetAndGetCurrentTime_ArtificialTimeIsReturned() {
        ConcretePolicy policy = new ConcretePolicy();
        long forced = 1_600_000_000_000L; // arbitrary epoch millis
        policy.setCurrentTime(forced);
        assertEquals("Artificial time should be returned by getCurrentTime()", forced, policy.getCurrentTime());
    }

    @Test
    public void testGetCurrentTime_WithoutArtificialTime_UsesSystemClock() {
        ConcretePolicy policy = new ConcretePolicy();
        // Ensure artificial time is cleared
        policy.setCurrentTime(-1);
        long before = System.currentTimeMillis();
        long now = policy.getCurrentTime();
        long after = System.currentTimeMillis();

        assertTrue("Returned time should be >= time before call", now >= before);
        assertTrue("Returned time should be <= time after call", now <= after);
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  setTimeBasedRollingPolicy() – field injection verification         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testSetTimeBasedRollingPolicy_StoresReference() throws Exception {
        ConcretePolicy policy = new ConcretePolicy();

        // A dummy rolling policy – we do not need any behaviour for this test.
        TimeBasedRollingPolicy<Object> dummy = new TimeBasedRollingPolicy<Object>() {
            @Override public void start() {}
            @Override public void stop() {}
            @Override public void rollover() {}
            @Override public String getActiveFileName() { return null; }
            @Override public boolean isTriggeringEvent(java.io.File activeFile, Object event) { return false; }
        };

        policy.setTimeBasedRollingPolicy(dummy);

        Object stored = getPrivateField(policy, "tbrp");
        assertSame("The policy should store the supplied TimeBasedRollingPolicy instance", dummy, stored);
    }

    /* ---------------------------------------------------------------------- */
    /* 4.  getArchiveRemover() – default (null)                               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetArchiveRemover_InitiallyNull() {
        ConcretePolicy policy = new ConcretePolicy();
        assertNull("ArchiveRemover should be null before any configuration", policy.getArchiveRemover());
    }

    /* ---------------------------------------------------------------------- */
    /* 5.  getElapsedPeriodsFileName() – default (null)                       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetElapsedPeriodsFileName_InitiallyNull() {
        ConcretePolicy policy = new ConcretePolicy();
        assertNull("elapsedPeriodsFileName should be null before start()", policy.getElapsedPeriodsFileName());
    }

    /* ---------------------------------------------------------------------- */
    /* 6.  getCurrentPeriodsFileNameWithoutCompressionSuffix() – NPE when tbrp is null */
    /* ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix_NullPolicy() {
        ConcretePolicy policy = new ConcretePolicy();
        // Ensure the internal tbrp reference is null
        try {
            setPrivateField(policy, "tbrp", null);
        } catch (Exception e) {
            fail("Reflection failed while clearing tbrp: " + e);
        }
        // This call must throw NPE because tbrp is required.
        policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();
    }

    /* ---------------------------------------------------------------------- */
    /* 7.  start() – IllegalStateException when the FileNamePattern lacks a DateToken */
    /* ---------------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testStart_ThrowsWhenDateTokenMissing() throws Exception {
        ConcretePolicy policy = new ConcretePolicy();

        // Minimal stub for TimeBasedRollingPolicy that provides a fileNamePattern
        // whose getPrimaryDateTokenConverter() returns null.
        class StubFileNamePattern {
            public DateTokenConverter<Object> getPrimaryDateTokenConverter() {
                return null; // simulate missing date token
            }

            public String getPattern() {
                return "stub-pattern";
            }
        }

        TimeBasedRollingPolicy<Object> stubPolicy = new TimeBasedRollingPolicy<Object>() {
            public StubFileNamePattern fileNamePattern = new StubFileNamePattern();

            @Override public void start() {}
            @Override public void stop() {}
            @Override public void rollover() {}
            @Override public String getActiveFileName() { return null; }
            @Override public boolean isTriggeringEvent(java.io.File activeFile, Object event) { return false; }
        };

        // Inject the stub into the policy
        setPrivateField(policy, "tbrp", stubPolicy);

        // Trigger start – it should detect the missing DateToken and throw.
        policy.start();
    }

    /* ---------------------------------------------------------------------- */
    /* 8.  start() – NullPointerException when tbrp itself is null            */
    /* ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testStart_NullPointerWhenPolicyIsNull() throws Exception {
        ConcretePolicy policy = new ConcretePolicy();

        // Explicitly set the internal tbrp to null (it is null by default,
        // but we set it via reflection for clarity).
        setPrivateField(policy, "tbrp", null);

        // This will attempt to dereference tbrp and therefore throw NPE.
        policy.start();
    }

    /* ---------------------------------------------------------------------- */
    /* 9.  stop() – ensure started flag is cleared                           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testStop_ClearsStartedFlag() throws Exception {
        ConcretePolicy policy = new ConcretePolicy();

        // Manually flip the started flag to true using reflection.
        setPrivateField(policy, "started", true);
        assertTrue("Pre‑condition: started flag should be true", policy.isStarted());

        // Call stop() and verify the flag is false.
        policy.stop();
        assertFalse("After stop() the started flag must be false", policy.isStarted());
    }

    /* ---------------------------------------------------------------------- */
    /* 10. computeNextCheck() – indirect verification via reflection        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testComputeNextCheck_ProducesFutureTimestamp() throws Exception {
        ConcretePolicy policy = new ConcretePolicy();

        // Build a RollingCalendar with a simple pattern that rolls daily.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        setPrivateField(policy, "rc", rc);

        // Choose a known timestamp (mid‑night of 2020‑01‑01 UTC)
        long timestamp = 1577836800000L; // 2020‑01‑01T00:00:00Z

        // Invoke the protected method via reflection.
        java.lang.reflect.Method m = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredMethod("computeNextCheck", long.class);
        m.setAccessible(true);
        long next = (Long) m.invoke(policy, timestamp);

        // The next check should be after the original timestamp.
        assertTrue("next check must be later than the supplied timestamp", next > timestamp);
    }

    /* ---------------------------------------------------------------------- */
    /* 11. withErrors() / isErrorFree() – error flag handling                 */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testErrorFlagTransitions() throws Exception {
        ConcretePolicy policy = new ConcretePolicy();

        // Initially errorFree should be true.
        java.lang.reflect.Method isErrorFree = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredMethod("isErrorFree");
        isErrorFree.setAccessible(true);
        assertTrue("Initially errorFree must be true", (Boolean) isErrorFree.invoke(policy));

        // Call withErrors() (protected) via reflection.
        java.lang.reflect.Method withErrors = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredMethod("withErrors");
        withErrors.setAccessible(true);
        withErrors.invoke(policy);

        // Now isErrorFree should return false.
        assertFalse("After withErrors() errorFree must be false", (Boolean) isErrorFree.invoke(policy));
    }
}
