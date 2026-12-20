package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.FileNamePattern;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBaseTest {

    /**
     * Concrete subclass that only needs to implement the abstract
     * {@link TimeBasedFileNamingAndTriggeringPolicyBase#isTriggeringEvent(File, Object)}
     * method.  All other behaviour is inherited from the base class.
     */
    static class MyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            // not relevant for the tests – always return false
            return false;
        }
    }

    /**
     * Helper that creates a {@link TimeBasedRollingPolicy} and injects the
     * required {@code fileNamePattern} and {@code fileNamePatternWithoutCompSuffix}
     * fields via reflection.  The concrete {@code TimeBasedRollingPolicy}
     * implementation is part of Logback and provides the fields we need.
     */
    private static TimeBasedRollingPolicy<Object> createRollingPolicy(String pattern,
                                                                      String patternWithoutCompSuffix) throws Exception {
        Context ctx = new ContextBase();

        // FileNamePattern is the class used by TimeBasedRollingPolicy to hold the pattern.
        // It provides the primary date token converter that the policy expects.
        FileNamePattern fp = new FileNamePattern(pattern, ctx);
        FileNamePattern fpNoComp = new FileNamePattern(patternWithoutCompSuffix, ctx);

        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();

        // The fields are protected in the real TimeBasedRollingPolicy implementation.
        // Use reflection to set them directly.
        Field fPattern = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        fPattern.setAccessible(true);
        fPattern.set(tbrp, fp);

        Field fPatternNoComp = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        fPatternNoComp.setAccessible(true);
        fPatternNoComp.set(tbrp, fpNoComp);

        // The method getParentsRawFileProperty() is used by the base class.
        // For the purpose of the tests we ensure it returns null.
        // The field is private; we set it to null via reflection.
        try {
            Field fParents = TimeBasedRollingPolicy.class.getDeclaredField("parentsRawFileProperty");
            fParents.setAccessible(true);
            fParents.set(tbrp, null);
        } catch (NoSuchFieldException ignored) {
            // Some Logback versions do not have this field – that's fine.
        }

        return tbrp;
    }

    @Test
    public void testDefaultState() {
        MyPolicy p = new MyPolicy();
        assertFalse("Policy should not be started by default", p.isStarted());
        assertTrue("Policy should be error‑free initially", p.isErrorFree());
        assertNull("ArchiveRemover is null before any configuration", p.getArchiveRemover());
    }

    @Test
    public void testStopResetsStartedFlag() {
        MyPolicy p = new MyPolicy();
        // The base class never flips the flag to true, but we can set it manually
        // to simulate a started policy and verify that stop() resets it.
        try {
            Field startedField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                    .getDeclaredField("started");
            startedField.setAccessible(true);
            startedField.set(p, true);
        } catch (Exception e) {
            fail("Unable to set started flag via reflection: " + e);
        }
        assertTrue(p.isStarted());
        p.stop();
        assertFalse(p.isStarted());
    }

    @Test
    public void testWithErrorsAndIsErrorFree() {
        MyPolicy p = new MyPolicy();
        assertTrue(p.isErrorFree());
        // invoke the protected helper that flips the flag
        p.withErrors();
        assertFalse(p.isErrorFree());
    }

    @Test
    public void testSetAndGetCurrentTime_Artificial() {
        MyPolicy p = new MyPolicy();

        // without artificial time the method should delegate to System.currentTimeMillis()
        long systemNow = System.currentTimeMillis();
        long returnedNow = p.getCurrentTime();
        assertTrue("Returned time should be close to system time", Math.abs(returnedNow - systemNow) < 2000L);

        // force an artificial time
        long forced = 1_600_000_000_000L; // some fixed epoch milli
        p.setCurrentTime(forced);
        assertEquals(forced, p.getCurrentTime());
    }

    @Test
    public void testSetDateInCurrentPeriod_andGetter() {
        MyPolicy p = new MyPolicy();
        long ts = 1_600_000_000_000L;
        p.setDateInCurrentPeriod(ts);
        // dateInCurrentPeriod is protected – read it via reflection
        try {
            Field dateField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                    .getDeclaredField("dateInCurrentPeriod");
            dateField.setAccessible(true);
            Instant stored = (Instant) dateField.get(p);
            assertEquals(Instant.ofEpochMilli(ts), stored);
        } catch (Exception e) {
            fail("Reflection failure: " + e);
        }
    }

    @Test
    public void testComputeNextCheck_DailyPeriodicity() throws Exception {
        MyPolicy p = new MyPolicy();

        // Use a daily pattern – the next check should be the start of the next day.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // inject the calendar
        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(p, rc);

        // 2023‑01‑01 10:15:30 UTC
        Instant now = Instant.parse("2023-01-01T10:15:30Z");
        long nextCheck = p.computeNextCheck(now.toEpochMilli());

        // Expected: 2023‑01‑02T00:00:00Z
        long expected = Instant.parse("2023-01-02T00:00:00Z").toEpochMilli();
        assertEquals("Next check should be start of next day", expected, nextCheck);
    }

    @Test
    public void testGetElapsedPeriodsFileName() throws Exception {
        MyPolicy p = new MyPolicy();
        // set the protected field directly
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("elapsedPeriodsFileName");
        f.setAccessible(true);
        f.set(p, "myElapsedFile.log");
        assertEquals("myElapsedFile.log", p.getElapsedPeriodsFileName());
    }

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() throws Exception {
        MyPolicy p = new MyPolicy();

        // Create a rolling policy with a known pattern.
        // The pattern will produce a predictable file name for a given Instant.
        TimeBasedRollingPolicy<Object> tbrp = createRollingPolicy(
                "log-%d{yyyy-MM-dd}.txt",   // pattern with extension (not used here)
                "log-%d{yyyy-MM-dd}"        // pattern without compression suffix
        );
        p.setTimeBasedRollingPolicy(tbrp);

        // Choose a fixed instant – 2023‑03‑15.
        Instant instant = Instant.parse("2023-03-15T00:00:00Z");
        // Inject the instant into the base class (dateInCurrentPeriod)
        Field dateField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("dateInCurrentPeriod");
        dateField.setAccessible(true);
        dateField.set(p, instant);

        String expected = "log-2023-03-15";
        assertEquals(expected, p.getCurrentPeriodsFileNameWithoutCompressionSuffix());
    }

    @Test
    public void testStart_WithValidPattern() throws Exception {
        MyPolicy p = new MyPolicy();

        // Use a pattern that contains a primary date token – daily pattern is collision free.
        TimeBasedRollingPolicy<Object> tbrp = createRollingPolicy(
                "app-%d{yyyy-MM-dd}.log",
                "app-%d{yyyy-MM-dd}"
        );
        p.setTimeBasedRollingPolicy(tbrp);

        // start the policy – it should initialise the next check and keep the errorFree flag true
        p.start();

        // Verify that the atomicNextCheck was set to a value > current time
        Field atomicField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("atomicNextCheck");
        atomicField.setAccessible(true);
        AtomicLong atomic = (AtomicLong) atomicField.get(p);
        assertTrue("atomicNextCheck should be > 0 after start", atomic.get() > 0L);
        assertTrue("Policy should be error‑free after successful start", p.isErrorFree());
    }

    @Test(expected = IllegalStateException.class)
    public void testStart_WithoutDateTokenThrows() throws Exception {
        MyPolicy p = new MyPolicy();

        // Pattern without any %d token – Logback will return null for the primary date token.
        TimeBasedRollingPolicy<Object> tbrp = createRollingPolicy(
                "static.log",
                "static"
        );
        p.setTimeBasedRollingPolicy(tbrp);

        // This should raise IllegalStateException as per the implementation.
        p.start();
    }

    @Test
    public void testStart_CollisionDetectedSetsErrorFlag() throws Exception {
        MyPolicy p = new MyPolicy();

        // Use a pattern that rolls every minute – this is NOT collision‑free.
        // The pattern "%d{yyyy-MM-dd-HH-mm}" generates a new file each minute.
        TimeBasedRollingPolicy<Object> tbrp = createRollingPolicy(
                "minute-%d{yyyy-MM-dd-HH-mm}.log",
                "minute-%d{yyyy-MM-dd-HH-mm}"
        );
        p.setTimeBasedRollingPolicy(tbrp);

        // start() should detect the collision possibility and call withErrors()
        p.start();

        // The error flag must be false after the call.
        assertFalse("Policy should report errors after a colliding pattern", p.isErrorFree());
    }

    @Test
    public void testAtomicNextCheckInitialisation() throws Exception {
        MyPolicy p = new MyPolicy();

        // Use a simple daily pattern – collision free.
        TimeBasedRollingPolicy<Object> tbrp = createRollingPolicy(
                "daily-%d{yyyy-MM-dd}.log",
                "daily-%d{yyyy-MM-dd}"
        );
        p.setTimeBasedRollingPolicy(tbrp);

        // Force a known current time
        long forcedNow = Instant.parse("2022-12-31T23:00:00Z").toEpochMilli();
        p.setCurrentTime(forcedNow);

        p.start();

        // Verify that the next check is the start of the next day (2023‑01‑01T00:00:00Z)
        Field atomicField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("atomicNextCheck");
        atomicField.setAccessible(true);
        AtomicLong atomic = (AtomicLong) atomicField.get(p);
        long expected = Instant.parse("2023-01-01T00:00:00Z").toEpochMilli();
        assertEquals("Next check should point to midnight of the next day", expected, atomic.get());
    }
}
