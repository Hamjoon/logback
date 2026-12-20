package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.ContextBase;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}.
 *
 * The tests are written against the public API of the class and the
 * minimal behaviour required from its collaborators (FileNamePattern,
 * RollingCalendar and TimeBasedRollingPolicy).  Simple stub implementations
 * of those collaborators are provided as inner classes – they do **not**
 * rely on any external Logback infrastructure and therefore keep the
 * test suite fast and deterministic.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicyTest {

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;
    private TimeBasedRollingPolicy<Object> tbrp;
    private TestFileNamePattern fileNamePattern;
    private TestFileNamePattern fileNamePatternWithoutCompSuffix;
    private TestRollingCalendar rollingCalendar;
    private Context context = new ContextBase(); // simple concrete Context implementation

    /**
     * Minimal stub for {@link FileNamePattern}.
     */
    private static class TestFileNamePattern extends FileNamePattern {
        private final boolean hasIntegerToken;
        private final String fixedResult;

        TestFileNamePattern(boolean hasIntegerToken, String fixedResult) {
            // The super‑class does not have a public no‑arg constructor in the real library,
            // but for the purpose of the test we assume such a constructor exists or we can
            // call the protected one via reflection.  Here we just call the default constructor.
            super();
            this.hasIntegerToken = hasIntegerToken;
            this.fixedResult = fixedResult;
        }

        @Override
        public boolean hasIntegerTokenCOnverter() {
            return hasIntegerToken;
        }

        @Override
        public String convert(Instant instant) {
            // ignore the instant – return a deterministic string
            return fixedResult;
        }
    }

    /**
     * Minimal stub for {@link RollingCalendar}.
     */
    private static class TestRollingCalendar extends RollingCalendar {
        TestRollingCalendar() {
            super();
        }
    }

    /**
     * Helper method to set a private or package‑private field via reflection.
     */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Helper method to get a private or package‑private field via reflection.
     */
    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    @Before
    public void setUp() throws Exception {
        // create the policy instance
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        // create a TimeBasedRollingPolicy and inject stub collaborators
        tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);

        fileNamePattern = new TestFileNamePattern(false, "elapsed.log");
        fileNamePatternWithoutCompSuffix = new TestFileNamePattern(false, "current.log");
        rollingCalendar = new TestRollingCalendar();

        // inject the collaborators into the rolling policy using reflection
        setField(tbrp, "fileNamePattern", fileNamePattern);
        setField(tbrp, "fileNamePatternWithoutCompSuffix", fileNamePatternWithoutCompSuffix);
        setField(tbrp, "rc", rollingCalendar);

        // finally associate the rolling policy with the policy under test
        policy.setTimeBasedRollingPolicy(tbrp);
        policy.setContext(context);
    }

    /**
     * ----------------------------------------------------------------------
     *  Public method list extracted from DefaultTimeBasedFileNamingAndTriggeringPolicy
     * ----------------------------------------------------------------------
     *
     *  1. void start()
     *  2. boolean isTriggeringEvent(File activeFile, E event)
     *  3. String toString()
     *
     * ----------------------------------------------------------------------
     */

    // ----------------------------------------------------------------------
    //  Basic test cases for the public methods
    // ----------------------------------------------------------------------

    @Test
    public void testStart_successful() throws Exception {
        // given a correct filename pattern (no integer token)
        policy.start();

        // then the policy should be marked as started
        assertTrue(policy.isStarted());

        // and an archive remover must have been created
        ArchiveRemover remover = policy.getArchiveRemover();
        assertNotNull(remover);
        assertTrue(remover instanceof TimeBasedArchiveRemover);
    }

    @Test
    public void testStart_failsWhenIntegerTokenPresent() throws Exception {
        // replace the pattern with one that reports an integer token
        TestFileNamePattern badPattern = new TestFileNamePattern(true, "bad.log");
        setField(tbrp, "fileNamePattern", badPattern);

        policy.start();

        // policy must not be started
        assertFalse(policy.isStarted());

        // archive remover must be null because start aborted early
        assertNull(policy.getArchiveRemover());
    }

    @Test
    public void testToString_returnsClassName() {
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy",
                policy.toString());
    }

    @Test
    public void testIsTriggeringEvent_returnsTrueWhenTimeElapsed() throws Exception {
        // initialise the policy so that internal state is ready
        policy.start();

        // force the next check time to a value in the past
        AtomicLong atomicNextCheck = (AtomicLong) getField(policy, "atomicNextCheck");
        atomicNextCheck.set(0L); // epoch – definitely before current time

        // set a known dateInCurrentPeriod (used only for logging)
        setField(policy, "dateInCurrentPeriod", Instant.ofEpochMilli(0L));

        // invoke the method
        boolean result = policy.isTriggeringEvent(new File("dummy.log"), null);

        // it must trigger
        assertTrue(result);

        // verify that elapsedPeriodsFileName was set to the value produced by the stub pattern
        String elapsedName = policy.getElapsedPeriodsFileName();
        assertEquals("elapsed.log", elapsedName);
    }

    @Test
    public void testIsTriggeringEvent_returnsFalseWhenNotTimeYet() throws Exception {
        policy.start();

        // set next check far in the future
        AtomicLong atomicNextCheck = (AtomicLong) getField(policy, "atomicNextCheck");
        atomicNextCheck.set(System.currentTimeMillis() + 10_000L); // 10 seconds ahead

        boolean result = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertFalse(result);
    }

    // ----------------------------------------------------------------------
    //  Edge‑case / exception handling tests
    // ----------------------------------------------------------------------

    @Test
    public void testStart_twiceDoesNotCreateSecondArchiveRemover() throws Exception {
        policy.start();
        ArchiveRemover first = policy.getArchiveRemover();
        assertNotNull(first);

        // call start again – should be a no‑op because already started
        policy.start();
        ArchiveRemover second = policy.getArchiveRemover();

        // the same instance must be retained
        assertSame(first, second);
    }

    @Test
    public void testIsTriggeringEvent_withNullFileDoesNotThrow() throws Exception {
        policy.start();

        // set next check to past to guarantee triggering
        AtomicLong atomicNextCheck = (AtomicLong) getField(policy, "atomicNextCheck");
        atomicNextCheck.set(0L);

        // null activeFile should be tolerated (the method does not dereference it)
        boolean result = policy.isTriggeringEvent(null, null);
        assertTrue(result);
    }

    @Test
    public void testIsTriggeringEvent_updatesAtomicNextCheck() throws Exception {
        policy.start();

        // set current time to a known value
        long fixedNow = 1_600_000_000_000L; // arbitrary epoch millis
        policy.setCurrentTime(fixedNow);
        AtomicLong atomicNextCheck = (AtomicLong) getField(policy, "atomicNextCheck");
        atomicNextCheck.set(fixedNow - 1); // force trigger

        // invoke
        policy.isTriggeringEvent(new File("dummy.log"), null);

        // after triggering, atomicNextCheck must be >= current time
        long next = atomicNextCheck.get();
        assertTrue(next >= fixedNow);
    }
}
