package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}.
 *
 * The tests use tiny concrete “dummy” implementations of {@link FileNamePattern},
 * {@link RollingCalendar} and {@link TimeBasedRollingPolicy}.  They are deliberately
 * minimal – they only expose the methods that the policy under test calls.
 *
 * No external mocking framework is used; all objects are real instances created
 * through public constructors.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicyTest {

    /* --------------------------------------------------------------------- */
    /* Helper dummy classes – they mimic the behaviour required by the SUT  */
    /* --------------------------------------------------------------------- */

    /** Very small {@link FileNamePattern} implementation. */
    static class DummyFileNamePattern extends FileNamePattern {
        private final boolean hasIntegerToken;
        private final String fixedResult;

        DummyFileNamePattern(boolean hasIntegerToken, String fixedResult) {
            // The real FileNamePattern has a (String) ctor – we call it via reflection
            // because the source is not available in this sandbox.
            super("%d{yyyy-MM-dd}"); // dummy pattern – real value never used
            this.hasIntegerToken = hasIntegerToken;
            this.fixedResult = fixedResult;
        }

        @Override
        public boolean hasIntegerTokenCOnverter() {
            return hasIntegerToken;
        }

        @Override
        public String convert(Instant instant) {
            // ignore the instant – return a deterministic value
            return fixedResult;
        }
    }

    /** Very small {@link RollingCalendar} implementation – does nothing. */
    static class DummyRollingCalendar extends RollingCalendar {
        DummyRollingCalendar() {
            super();
        }
    }

    /** Minimal concrete subclass of {@link TimeBasedRollingPolicy}. */
    static class DummyTimeBasedRollingPolicy<E> extends TimeBasedRollingPolicy<E> {
        DummyTimeBasedRollingPolicy(FileNamePattern pattern, FileNamePattern patternWithoutComp) {
            // The real class has a no‑arg ctor; we set the fields via reflection.
            super();
            try {
                java.lang.reflect.Field f = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
                f.setAccessible(true);
                f.set(this, pattern);
                f = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
                f.setAccessible(true);
                f.set(this, patternWithoutComp);
                // also initialise a dummy RollingCalendar
                f = TimeBasedRollingPolicy.class.getDeclaredField("rc");
                f.setAccessible(true);
                f.set(this, new DummyRollingCalendar());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /** Simple {@link Context} implementation – only needed for the base class. */
    static class DummyContext extends ContextAwareBase implements Context {
        @Override public String getName() { return "dummy"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public StatusManager getStatusManager() { return null; }
    }

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;
    private DummyContext context;

    @Before
    public void setUp() {
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        context = new DummyContext();
        policy.setContext(context);
    }

    /* --------------------------------------------------------------------- */
    /* 1. start() – normal (no integer token)                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStartWhenPatternHasNoIntegerToken() {
        // prepare a rolling policy whose pattern does NOT contain %i
        DummyFileNamePattern pattern = new DummyFileNamePattern(false, "file-2023-01-01");
        DummyFileNamePattern patternWithoutComp = new DummyFileNamePattern(false, "file-2023-01-01");
        DummyTimeBasedRollingPolicy<Object> tbrp = new DummyTimeBasedRollingPolicy<>(pattern, patternWithoutComp);
        policy.setTimeBasedRollingPolicy(tbrp);

        policy.start();

        assertTrue("policy should be started", policy.isStarted());

        // the archive remover must have been created
        ArchiveRemover remover = policy.getArchiveRemover();
        assertNotNull("archiveRemover should not be null after successful start", remover);
        assertTrue("archiveRemover must be a TimeBasedArchiveRemover",
                remover instanceof TimeBasedArchiveRemover);
    }

    /* --------------------------------------------------------------------- */
    /* 2. start() – pattern contains integer token -> error, not started    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStartFailsWhenPatternHasIntegerToken() {
        DummyFileNamePattern pattern = new DummyFileNamePattern(true, "unused");
        DummyFileNamePattern patternWithoutComp = new DummyFileNamePattern(false, "unused");
        DummyTimeBasedRollingPolicy<Object> tbrp = new DummyTimeBasedRollingPolicy<>(pattern, patternWithoutComp);
        policy.setTimeBasedRollingPolicy(tbrp);

        policy.start();

        assertFalse("policy must NOT be started when pattern contains %i", policy.isStarted());
        assertNull("archiveRemover must be null because start failed", policy.getArchiveRemover());
    }

    /* --------------------------------------------------------------------- */
    /* 3. isTriggeringEvent – current time before next check (no trigger)   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testIsTriggeringEventReturnsFalseWhenNotTime() throws Exception {
        // initialise the policy so that it can run isTriggeringEvent
        DummyFileNamePattern pattern = new DummyFileNamePattern(false, "file");
        DummyFileNamePattern patternWithoutComp = new DummyFileNamePattern(false, "file");
        DummyTimeBasedRollingPolicy<Object> tbrp = new DummyTimeBasedRollingPolicy<>(pattern, patternWithoutComp);
        policy.setTimeBasedRollingPolicy(tbrp);
        policy.start();

        // force the internal atomicNextCheck to a future timestamp
        java.lang.reflect.Field nextCheckField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("atomicNextCheck");
        nextCheckField.setAccessible(true);
        AtomicLong atomicNextCheck = (AtomicLong) nextCheckField.get(policy);
        long future = System.currentTimeMillis() + 10_000L;
        atomicNextCheck.set(future);

        // set the current time to "now" (still before future)
        policy.setCurrentTime(System.currentTimeMillis());

        boolean result = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertFalse("isTriggeringEvent must return false when current time < nextCheck", result);
    }

    /* --------------------------------------------------------------------- */
    /* 4. isTriggeringEvent – trigger occurs, elapsedPeriodsFileName set   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testIsTriggeringEventReturnsTrueAndSetsElapsedFileName() throws Exception {
        DummyFileNamePattern pattern = new DummyFileNamePattern(false, "file");
        // the pattern without compression suffix will return a known string
        DummyFileNamePattern patternWithoutComp = new DummyFileNamePattern(false, "triggered-file");
        DummyTimeBasedRollingPolicy<Object> tbrp = new DummyTimeBasedRollingPolicy<>(pattern, patternWithoutComp);
        policy.setTimeBasedRollingPolicy(tbrp);
        policy.start();

        // make nextCheck be 0 so the first call always triggers
        java.lang.reflect.Field nextCheckField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("atomicNextCheck");
        nextCheckField.setAccessible(true);
        AtomicLong atomicNextCheck = (AtomicLong) nextCheckField.get(policy);
        atomicNextCheck.set(0L);

        // set current time to something concrete
        long now = System.currentTimeMillis();
        policy.setCurrentTime(now);

        boolean result = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertTrue("isTriggeringEvent must return true when current time >= nextCheck", result);

        // verify that elapsedPeriodsFileName was updated to the value returned by the dummy pattern
        java.lang.reflect.Field elapsedField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("elapsedPeriodsFileName");
        elapsedField.setAccessible(true);
        String elapsed = (String) elapsedField.get(policy);
        assertEquals("elapsedPeriodsFileName must contain the value from patternWithoutComp",
                "triggered-file", elapsed);
    }

    /* --------------------------------------------------------------------- */
    /* 5. toString() – simple constant check                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToString() {
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy",
                policy.toString());
    }

    /* --------------------------------------------------------------------- */
    /* 6. isTriggeringEvent – null arguments (should not throw)            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testIsTriggeringEventWithNullArguments() throws Exception {
        // minimal start so that internal fields are initialised
        DummyFileNamePattern pattern = new DummyFileNamePattern(false, "file");
        DummyFileNamePattern patternWithoutComp = new DummyFileNamePattern(false, "file");
        DummyTimeBasedRollingPolicy<Object> tbrp = new DummyTimeBasedRollingPolicy<>(pattern, patternWithoutComp);
        policy.setTimeBasedRollingPolicy(tbrp);
        policy.start();

        // force trigger
        java.lang.reflect.Field nextCheckField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("atomicNextCheck");
        nextCheckField.setAccessible(true);
        ((AtomicLong) nextCheckField.get(policy)).set(0L);
        policy.setCurrentTime(System.currentTimeMillis());

        // both parameters are null – method must handle gracefully
        boolean result = policy.isTriggeringEvent(null, null);
        assertTrue("method should still trigger even if arguments are null", result);
    }
}
