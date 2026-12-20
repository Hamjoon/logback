package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class DefaultTimeBasedFileNamingAndTriggeringPolicyTest {

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;
    private TimeBasedRollingPolicy<Object> tbrp;

    /**
     * Utility to set a (possibly private) field via reflection.
     */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Utility to get a (possibly private) field via reflection.
     */
    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    @Before
    public void setUp() throws Exception {
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        tbrp = new TimeBasedRollingPolicy<>();

        // Minimal required objects for the rolling policy
        RollingCalendar rc = new RollingCalendar(); // default constructor as per API
        setField(tbrp, "rc", rc);

        // The policy needs a reference to the rolling policy before start()
        policy.setTimeBasedRollingPolicy(tbrp);
    }

    @Test
    public void testStartWithIntegerTokenAddsErrorAndDoesNotStart() throws Exception {
        // pattern containing integer token %i
        FileNamePattern intPattern = new FileNamePattern("%i.log", new RollingCalendar());
        setField(tbrp, "fileNamePattern", intPattern);
        setField(tbrp, "fileNamePatternWithoutCompSuffix", intPattern);

        policy.start();

        // Policy should not be marked as started
        assertFalse("Policy must not be started when pattern contains %i", policy.isStarted());

        // Archive remover must be null because start aborted early
        assertNull("Archive remover must be null when start fails", policy.getArchiveRemover());
    }

    @Test
    public void testStartWithoutIntegerTokenStartsAndCreatesArchiveRemover() throws Exception {
        // pattern without integer token
        FileNamePattern pattern = new FileNamePattern("log-%d{yyyy-MM-dd}.log", new RollingCalendar());
        setField(tbrp, "fileNamePattern", pattern);
        setField(tbrp, "fileNamePatternWithoutCompSuffix", pattern);

        policy.start();

        assertTrue("Policy should be started when pattern is valid", policy.isStarted());

        ArchiveRemover remover = policy.getArchiveRemover();
        assertNotNull("ArchiveRemover must be created", remover);
        assertTrue("ArchiveRemover must be an instance of TimeBasedArchiveRemover",
                remover instanceof TimeBasedArchiveRemover);
    }

    @Test
    public void testIsTriggeringEventWhenTimeExceeded() throws Exception {
        // Use a valid pattern so that start() succeeds
        FileNamePattern pattern = new FileNamePattern("log-%d{yyyy-MM-dd}.log", new RollingCalendar());
        setField(tbrp, "fileNamePattern", pattern);
        setField(tbrp, "fileNamePatternWithoutCompSuffix", pattern);
        policy.start();
        assertTrue(policy.isStarted());

        // Force atomicNextCheck to a past value (e.g., epoch 0)
        AtomicLong atomicNextCheck = (AtomicLong) getField(policy, "atomicNextCheck");
        atomicNextCheck.set(0L);

        // Set an initial dateInCurrentPeriod (required for elapsed period computation)
        Instant now = Instant.now();
        setField(policy, "dateInCurrentPeriod", now);

        // Simulate current time far in the future
        long futureTime = now.toEpochMilli() + 86_400_000L; // +1 day
        policy.setCurrentTime(futureTime);

        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertTrue("Triggering should occur when current time >= next check", triggered);

        // Verify that elapsedPeriodsFileName has been set
        String elapsedFileName = (String) getField(policy, "elapsedPeriodsFileName");
        assertNotNull("elapsedPeriodsFileName must be set after triggering", elapsedFileName);
        // The name should be the conversion of the instant that represented the *previous* period
        // (which is the value we set as dateInCurrentPeriod before the call)
        String expected = pattern.convert(now);
        assertEquals("Elapsed period file name must match pattern conversion", expected, elapsedFileName);

        // Verify that atomicNextCheck has been updated to a value greater than current time
        long newNextCheck = atomicNextCheck.get();
        assertTrue("Next check must be in the future", newNextCheck > futureTime);
    }

    @Test
    public void testIsTriggeringEventWhenNotTimeYet() throws Exception {
        // Use a valid pattern so that start() succeeds
        FileNamePattern pattern = new FileNamePattern("log-%d{yyyy-MM-dd}.log", new RollingCalendar());
        setField(tbrp, "fileNamePattern", pattern);
        setField(tbrp, "fileNamePatternWithoutCompSuffix", pattern);
        policy.start();
        assertTrue(policy.isStarted());

        // Force atomicNextCheck to a future value
        AtomicLong atomicNextCheck = (AtomicLong) getField(policy, "atomicNextCheck");
        long futureCheck = System.currentTimeMillis() + 10_000L; // 10 seconds ahead
        atomicNextCheck.set(futureCheck);

        // Set current time to now (which is less than futureCheck)
        long now = System.currentTimeMillis();
        policy.setCurrentTime(now);

        // Ensure elapsedPeriodsFileName is null before call
        setField(policy, "elapsedPeriodsFileName", null);

        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertFalse("Triggering must NOT occur when current time < next check", triggered);

        // elapsedPeriodsFileName must remain null
        String elapsedFileName = (String) getField(policy, "elapsedPeriodsFileName");
        assertNull("elapsedPeriodsFileName must stay null when not triggered", elapsedFileName);

        // atomicNextCheck must stay unchanged
        assertEquals("atomicNextCheck must stay unchanged when not triggered", futureCheck, atomicNextCheck.get());
    }

    @Test
    public void testToStringProvidesClassName() {
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy",
                policy.toString());
    }
}
