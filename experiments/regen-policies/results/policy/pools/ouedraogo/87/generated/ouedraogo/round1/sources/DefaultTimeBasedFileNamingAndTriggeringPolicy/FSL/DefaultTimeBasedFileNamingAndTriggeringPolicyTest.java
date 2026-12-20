package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;


import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;

/**
 * Unit tests for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}.
 *
 * The tests are written only with the public and protected API that is
 * declared in the source snippets supplied in the task description.
 * No external mocking frameworks are used – concrete helper classes are
 * subclassed where a specific behaviour is required.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicyTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * A {@link FileNamePattern} that can be configured to either claim that it
     * contains an integer token (%i) or not, and that returns a deterministic
     * string from {@link #convert(Instant)}.
     *
     * The real {@code FileNamePattern} constructor is not described, but the
     * source of Logback provides a constructor that accepts a pattern string.
     * We simply delegate to that constructor (passing the pattern argument) and
     * then override the two methods we need.
     */
    private static class DummyFileNamePattern extends FileNamePattern {
        private final boolean hasIntegerToken;
        private final String conversionResult;

        public DummyFileNamePattern(String pattern, boolean hasIntegerToken, String conversionResult) {
            // The real FileNamePattern has a (String) ctor – we invoke it.
            super(pattern);
            this.hasIntegerToken = hasIntegerToken;
            this.conversionResult = conversionResult;
        }

        @Override
        public boolean hasIntegerTokenCOnverter() {
            return hasIntegerToken;
        }

        @Override
        public String convert(Instant instant) {
            // ignore the instant – return the pre‑configured string
            return conversionResult;
        }
    }

    /**
     * A minimal {@link RollingCalendar}. The real class has a public no‑arg
     * constructor, which is sufficient for the {@code TimeBasedArchiveRemover}
     * used inside {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#start()}.
     */
    private static class DummyRollingCalendar extends RollingCalendar {
        public DummyRollingCalendar() {
            super();
        }
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Utility to read a private field via reflection.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /* --------------------------------------------------------------------- */
    /* Tests                                                                */
    /* --------------------------------------------------------------------- */

    /**
     * Verify that {@code start()} refuses to start when the supplied
     * {@link FileNamePattern} contains an integer token (%i).  The policy must
     * report an error (via {@code addError}) and remain in the stopped state.
     */
    @Test
    public void testStartFailsWhenPatternHasIntegerToken() throws Exception {
        // -------------------------------------------------
        // 1. Build a TimeBasedRollingPolicy with a dummy pattern
        // -------------------------------------------------
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();

        DummyFileNamePattern patternWithInt = new DummyFileNamePattern(
                "log-%d{yyyy-MM-dd}.%i.log",   // pattern containing %i
                true,                         // hasIntegerToken = true
                "ignored"
        );

        // The rolling policy holds two FileNamePattern fields:
        //   fileNamePattern                – used for validation
        //   fileNamePatternWithoutCompSuffix – used for conversion
        // We set both to the same dummy instance (the concrete class only
        // cares about the boolean flag).
        setField(tbrp, "fileNamePattern", patternWithInt);
        setField(tbrp, "fileNamePatternWithoutCompSuffix", patternWithInt);
        // Also set a dummy RollingCalendar (required later by the archive remover)
        setField(tbrp, "rc", new DummyRollingCalendar());

        // -------------------------------------------------
        // 2. Create the policy under test and wire the rolling policy
        // -------------------------------------------------
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setTimeBasedRollingPolicy(tbrp);
        // a Context is required for the base class – we can use a simple stub
        Context dummyContext = new ContextBase();
        policy.setContext(dummyContext);

        // -------------------------------------------------
        // 3. Start the policy – it should detect the integer token and refuse to start
        // -------------------------------------------------
        policy.start();

        // The Base class keeps the started flag in a protected field called "started"
        // (the real implementation does).  We read it via reflection.
        boolean started = (boolean) getField(policy, "started");
        assertFalse("Policy must not be started when pattern contains %i", started);

        // The error message is stored in the StatusManager.  Verify that at least one error was recorded.
        StatusManager sm = dummyContext.getStatusManager();
        assertNotNull("StatusManager should be present", sm);
        assertTrue("An error status should have been added",
                sm.getCopyOfStatusList().stream().anyMatch(s -> s.getLevel() == Status.ERROR));
    }

    /**
     * Verify that {@code start()} succeeds when the pattern does **not**
     * contain an integer token.  The policy must create a {@link TimeBasedArchiveRemover}
     * and set the {@code started} flag to {@code true}.
     */
    @Test
    public void testStartSucceedsWhenPatternHasNoIntegerToken() throws Exception {
        // -------------------------------------------------
        // 1. Prepare a rolling policy with a safe pattern
        // -------------------------------------------------
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();

        DummyFileNamePattern safePattern = new DummyFileNamePattern(
                "log-%d{yyyy-MM-dd}.log", // no %i token
                false,
                "log-2024-01-01.log"
        );

        setField(tbrp, "fileNamePattern", safePattern);
        setField(tbrp, "fileNamePatternWithoutCompSuffix", safePattern);
        setField(tbrp, "rc", new DummyRollingCalendar());

        // -------------------------------------------------
        // 2. Build the policy and attach the rolling policy
        // -------------------------------------------------
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setTimeBasedRollingPolicy(tbrp);
        Context dummyContext = new ContextBase();
        policy.setContext(dummyContext);

        // -------------------------------------------------
        // 3. Invoke start()
        // -------------------------------------------------
        policy.start();

        // Verify the internal started flag
        boolean started = (boolean) getField(policy, "started");
        assertTrue("Policy should be started when pattern is valid", started);

        // Verify that an archive remover was created and injected
        ArchiveRemover remover = policy.getArchiveRemover();
        assertNotNull("ArchiveRemover must be created", remover);
        assertTrue("ArchiveRemover must be an instance of TimeBasedArchiveRemover",
                remover instanceof TimeBasedArchiveRemover);
    }

    /**
     * Verify the behaviour of {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#isTriggeringEvent(File, Object)}.
     *
     * The test forces the internal {@code atomicNextCheck} to a time that is already
     * in the past, so the method must return {@code true}, update the elapsed‑period
     * file name and compute a new next‑check timestamp.
     */
    @Test
    public void testIsTriggeringEventWhenPeriodElapsed() throws Exception {
        // -------------------------------------------------
        // 1. Set up a rolling policy with a deterministic pattern
        // -------------------------------------------------
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();

        final String expectedFileName = "log-2024-01-01.log";
        DummyFileNamePattern pattern = new DummyFileNamePattern(
                "log-%d{yyyy-MM-dd}.log",
                false,
                expectedFileName
        );

        setField(tbrp, "fileNamePattern", pattern);
        setField(tbrp, "fileNamePatternWithoutCompSuffix", pattern);
        setField(tbrp, "rc", new DummyRollingCalendar());

        // -------------------------------------------------
        // 2. Create policy, wire everything and start it
        // -------------------------------------------------
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setTimeBasedRollingPolicy(tbrp);
        Context dummyContext = new ContextBase();
        policy.setContext(dummyContext);
        policy.start();

        // -------------------------------------------------
        // 3. Manipulate the internal next‑check timestamp so that it is in the past
        // -------------------------------------------------
        // The base class stores the next check in an AtomicLong called "atomicNextCheck".
        // We set it to 0 (epoch) which is definitely before the current time.
        java.util.concurrent.atomic.AtomicLong atomicNextCheck = (java.util.concurrent.atomic.AtomicLong)
                getField(policy, "atomicNextCheck");
        atomicNextCheck.set(0L);

        // -------------------------------------------------
        // 4. Call isTriggeringEvent and verify the result
        // -------------------------------------------------
        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), new Object());
        assertTrue("Triggering should occur when current time >= next check", triggered);

        // After a successful trigger, the policy must have stored the elapsed‑period file name.
        assertEquals("Elapsed periods file name must be set from the pattern conversion",
                expectedFileName, policy.getElapsedPeriodsFileName());

        // The atomicNextCheck must have been updated to a value greater than now.
        long now = policy.getCurrentTime();
        long newNextCheck = atomicNextCheck.get();
        assertTrue("Next check must be in the future", newNextCheck > now);
    }

    /**
     * Verify that {@code isTriggeringEvent} returns {@code false} when the current
     * time has not yet reached the scheduled next check.
     */
    @Test
    public void testIsTriggeringEventWhenNotElapsed() throws Exception {
        // -------------------------------------------------
        // 1. Minimal rolling policy (pattern without %i)
        // -------------------------------------------------
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        DummyFileNamePattern pattern = new DummyFileNamePattern(
                "log-%d{yyyy-MM-dd}.log",
                false,
                "unused"
        );
        setField(tbrp, "fileNamePattern", pattern);
        setField(tbrp, "fileNamePatternWithoutCompSuffix", pattern);
        setField(tbrp, "rc", new DummyRollingCalendar());

        // -------------------------------------------------
        // 2. Policy under test
        // -------------------------------------------------
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setTimeBasedRollingPolicy(tbrp);
        Context dummyContext = new ContextBase();
        policy.setContext(dummyContext);
        policy.start();

        // -------------------------------------------------
        // 3. Force the next‑check timestamp far into the future
        // -------------------------------------------------
        java.util.concurrent.atomic.AtomicLong atomicNextCheck = (java.util.concurrent.atomic.AtomicLong)
                getField(policy, "atomicNextCheck");
        long farFuture = System.currentTimeMillis() + 24L * 60 * 60 * 1000; // +1 day
        atomicNextCheck.set(farFuture);

        // -------------------------------------------------
        // 4. Invoke isTriggeringEvent – should be false
        // -------------------------------------------------
        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), new Object());
        assertFalse("Triggering must not occur when current time < next check", triggered);
    }

    /**
     * Simple sanity check for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#toString()}.
     */
    @Test
    public void testToString() {
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy",
                policy.toString());
    }

    /* --------------------------------------------------------------------- */
    /* Minimal stub for Context – the real Logback Context is an interface    */
    /* with a concrete implementation called ContextBase.  For the purpose   */
    /* of these unit tests we can use the real class (it lives in the same   */
    /* package in the original library).                                      */
    /* --------------------------------------------------------------------- */
    private static class ContextBase extends ContextAwareBase implements Context {
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) { /* no‑op */ }
    }
}
