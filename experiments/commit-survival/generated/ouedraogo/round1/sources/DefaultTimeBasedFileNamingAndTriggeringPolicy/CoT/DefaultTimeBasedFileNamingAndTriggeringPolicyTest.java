/*********************************************************************************************
 *  JUnit‑4 test suite for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}
 *
 *  The tests cover:
 *   1. Public API extraction
 *   2. Normal behaviour of the three public methods (start, isTriggeringEvent, toString)
 *   3. Edge‑case / error handling for start() when the file‑name pattern contains an
 *      integer token and for isTriggeringEvent() when the next‑check time has not been
 *      reached.
 *
 *  The test class builds real Logback objects (no Mockito) and, where necessary, uses
 *  reflection to initialise protected fields that are otherwise only set by the Logback
 *  infrastructure.  This approach respects the restriction *“Construct real objects
 *  through the constructors or factory methods shown instead of mocking”* while still
 *  allowing the policy to be exercised in isolation.
 *
 *  Author:  Test‑generation‑assistant
 *  Date:    2026‑12‑13
 *********************************************************************************************/

package ch.qos.logback.core.rolling;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.ContextBase;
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

/**
 * Test class for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicyTest {

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;
    private TimeBasedRollingPolicy<Object> tbrp;
    private FileNamePattern normalPattern;
    private FileNamePattern integerTokenPattern;
    private RollingCalendar rc;

    /**
     * Helper method that forces a protected field to a given value using reflection.
     */
    private static void setProtectedField(Object target, String fieldName, Object value)
            throws Exception {
        Field f = target.getClass().getSuperclass();               // go to the direct superclass
        while (f != null && !f.getName().equals(fieldName)) {
            f = f.getSuperclass();
        }
        if (f == null) {
            // field is declared in the direct class (e.g. in DefaultTimeBasedFileNamingAndTriggeringPolicy)
            f = target.getClass().getDeclaredField(fieldName);
        }
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Helper method that reads a protected field using reflection.
     */
    private static Object getProtectedField(Object target, String fieldName)
            throws Exception {
        Field f = target.getClass().getSuperclass();               // walk up hierarchy
        while (f != null && !f.getName().equals(fieldName)) {
            f = f.getSuperclass();
        }
        if (f == null) {
            f = target.getClass().getDeclaredField(fieldName);
        }
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Minimal concrete subclass of {@link FileNamePattern} that lets us decide the
     * return value of {@code hasIntegerTokenCOnverter()}.
     */
    private static class TestableFileNamePattern extends FileNamePattern {
        private final boolean hasIntegerToken;

        public TestableFileNamePattern(String pattern, boolean hasIntegerToken) {
            // The real FileNamePattern has a constructor that takes the pattern string and
            // a *ConverterMap* (may be null).  Passing {@code null} works for the purpose of
            // these tests because the method we need to override does not use the map.
            super(pattern, null);
            this.hasIntegerToken = hasIntegerToken;
        }

        @Override
        public boolean hasIntegerTokenCOnverter() {
            return hasIntegerToken;
        }

        @Override
        public String convert(Instant instant) {
            // Simple deterministic conversion – the exact format is not important for the
            // policy logic.  We just need a non‑null string.
            return "converted-" + instant.toString();
        }
    }

    @Before
    public void setUp() throws Exception {
        // -------------------------------------------------------------------------
        // 1. Create a policy instance and a minimal context
        // -------------------------------------------------------------------------
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        ContextBase context = new ContextBase();
        policy.setContext(context);

        // -------------------------------------------------------------------------
        // 2. Build a TimeBasedRollingPolicy – the real class has a public no‑arg ctor
        // -------------------------------------------------------------------------
        tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);

        // -------------------------------------------------------------------------
        // 3. Create two FileNamePattern objects:
        //    a) normalPattern – does NOT contain an integer token
        //    b) integerTokenPattern – DOES contain an integer token
        // -------------------------------------------------------------------------
        normalPattern = new TestableFileNamePattern("log-%d{yyyy-MM-dd}.log", false);
        integerTokenPattern = new TestableFileNamePattern("log-%i.log", true);

        // -------------------------------------------------------------------------
        // 4. RollingCalendar – the real implementation has a public no‑arg ctor.
        // -------------------------------------------------------------------------
        rc = new RollingCalendar();

        // -------------------------------------------------------------------------
        // 5. Wire the rolling policy into the policy (the field is protected in the
        //    superclass).  We use reflection because the setter is defined in the
        //    superclass (setTimeBasedRollingPolicy) but the field name is `tbrp`.
        // -------------------------------------------------------------------------
        setProtectedField(policy, "tbrp", tbrp);
        // also set the rolling calendar that the base class uses internally
        setProtectedField(policy, "rc", rc);
    }

    // -------------------------------------------------------------------------
    // 1. PUBLIC METHOD LIST (extracted manually)
    // -------------------------------------------------------------------------
    //   void start()
    //   boolean isTriggeringEvent(File activeFile, Object event)
    //   String toString()
    // -------------------------------------------------------------------------

    // -------------------------------------------------------------------------
    // 2. BASIC TESTS FOR THE NORMAL PATH
    // -------------------------------------------------------------------------

    @Test
    public void testStart_NormalPattern_ShouldStartSuccessfully() throws Exception {
        // Arrange: inject a pattern that does NOT contain an integer token
        setProtectedField(tbrp, "fileNamePattern", normalPattern);
        setProtectedField(tbrp, "fileNamePatternWithoutCompSuffix", normalPattern);

        // Act
        policy.start();

        // Assert: the policy reports started, and an archive remover has been created
        Boolean started = (Boolean) getProtectedField(policy, "started");
        assertTrue("Policy should be marked as started", started);

        Object archiveRemover = getProtectedField(policy, "archiveRemover");
        assertNotNull("ArchiveRemover must be non‑null after successful start", archiveRemover);
        assertTrue("ArchiveRemover must be an instance of TimeBasedArchiveRemover",
                archiveRemover instanceof TimeBasedArchiveRemover);
    }

    @Test
    public void testIsTriggeringEvent_WhenTimeHasElapsed_ShouldReturnTrueAndUpdateState()
            throws Exception {
        // Arrange: start the policy with a normal pattern so that internal fields are
        //          initialised (the start() method also initialises atomicNextCheck).
        setProtectedField(tbrp, "fileNamePattern", normalPattern);
        setProtectedField(tbrp, "fileNamePatternWithoutCompSuffix", normalPattern);
        policy.start();

        // Force the "next check" time to a known past value
        AtomicLong atomicNextCheck = (AtomicLong) getProtectedField(policy, "atomicNextCheck");
        atomicNextCheck.set(0L); // any timestamp <= current time will trigger

        // Ensure the current period is set to a known instant (so that the conversion can be verified)
        Instant knownInstant = Instant.parse("2020-01-01T00:00:00Z");
        setProtectedField(policy, "dateInCurrentPeriod", knownInstant);

        // Act
        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), new Object());

        // Assert
        assertTrue("isTriggeringEvent must return true when current time >= next check", triggered);

        // Verify that the elapsed‑period file name has been updated
        String elapsedFileName = policy.getElapsedPeriodsFileName();
        assertEquals("Converted file name must match the pattern conversion",
                normalPattern.convert(knownInstant), elapsedFileName);

        // Verify that the next check time has been recomputed (it must be > current time)
        long nextCheck = atomicNextCheck.get();
        long now = policy.getCurrentTime();
        assertTrue("Next check must be in the future", nextCheck > now);
    }

    @Test
    public void testIsTriggeringEvent_WhenTimeHasNotElapsed_ShouldReturnFalse() throws Exception {
        // Arrange: start the policy normally
        setProtectedField(tbrp, "fileNamePattern", normalPattern);
        setProtectedField(tbrp, "fileNamePatternWithoutCompSuffix", normalPattern);
        policy.start();

        // Set the next‑check time far in the future
        AtomicLong atomicNextCheck = (AtomicLong) getProtectedField(policy, "atomicNextCheck");
        long future = policy.getCurrentTime() + 10_000L; // 10 seconds ahead
        atomicNextCheck.set(future);

        // Act
        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), new Object());

        // Assert
        assertFalse("isTriggeringEvent must return false when current time < next check", triggered);
    }

    @Test
    public void testToString_ReturnsExactClassIdentifier() {
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy",
                policy.toString());
    }

    // -------------------------------------------------------------------------
    // 3. EDGE‑CASE / EXCEPTION TESTS
    // -------------------------------------------------------------------------

    @Test
    public void testStart_WithIntegerTokenPattern_ShouldNotStartAndAddError() throws Exception {
        // Arrange: inject a pattern that contains an integer token (%i)
        setProtectedField(tbrp, "fileNamePattern", integerTokenPattern);
        setProtectedField(tbrp, "fileNamePatternWithoutCompSuffix", integerTokenPattern);

        // Capture the status manager to verify that an error was logged
        ContextBase context = (ContextBase) policy.getContext();
        TestStatusManager statusManager = new TestStatusManager();
        setProtectedField(context, "statusManager", statusManager);

        // Act
        policy.start();

        // Assert: the policy must not be marked as started
        Boolean started = (Boolean) getProtectedField(policy, "started");
        assertFalse("Policy must not be started when integer token is present", started);

        // The error message must contain the expected text
        String lastError = statusManager.getLastErrorMessage();
        assertNotNull("An error status must have been recorded", lastError);
        assertThat(lastError, Matchers.containsString("INTEGER TOKEN"));
        assertThat(lastError, Matchers.containsString("%i"));
    }

    @Test
    public void testStart_WhenBaseIsErrorFreeIsFalse_ShouldExitEarly() throws Exception {
        // Arrange: force the base class to report an error condition.
        // The base class stores a boolean `errorFree` (protected).  We flip it to false.
        setProtectedField(policy, "errorFree", Boolean.FALSE);

        // Act – calling start() should immediately return without touching internal state.
        policy.start();

        // Assert: started flag must stay false and archiveRemover must stay null.
        Boolean started = (Boolean) getProtectedField(policy, "started");
        assertFalse("Policy must not be started when base reports errors", started);
        Object archiveRemover = getProtectedField(policy, "archiveRemover");
        assertNull("ArchiveRemover must remain null when start aborts early", archiveRemover);
    }

    // -------------------------------------------------------------------------
    // 4. Helper class to capture status messages emitted by ContextAwareBase
    // -------------------------------------------------------------------------
    private static class TestStatusManager implements StatusManager {
        private String lastErrorMessage;

        @Override
        public void add(Status status) {
            if (status.getLevel() == Status.ERROR) {
                lastErrorMessage = status.getMessage();
            }
        }

        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) { lastErrorMessage = msg; }
        @Override public void addError(String msg, Throwable ex) { lastErrorMessage = msg; }
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, int i1) {}
        @Override public void addAll(StatusManager statusManager) {}
        @Override public void addAll(StatusManager statusManager, int i) {}
        @Override public void addAll(StatusManager statusManager, int i, int i1) {}
        @Override public void clear() {}
        @Override public List<Status> getCopyOfStatusList() { return null; }
        @Override public List<Status> getCopyOfStatusList(int i) { return null; }
        @Override public List<Status> getCopyOfStatusList(int i, int i1) { return null; }
        @Override public boolean contains(Status status) { return false; }
        @Override public boolean contains(Status status, int i) { return false; }
        @Override public boolean contains(Status status, int i, int i1) { return false; }
        @Override public long getCountSinceReset() { return 0; }
        @Override public long getCountSinceReset(int i) { return 0; }
        @Override public long getCountSinceReset(int i, int i1) { return 0; }
        @Override public void reset() {}
        @Override public void setLevel(int i) {}
        @Override public int getLevel() { return 0; }
        @Override public void setReset(boolean b) {}
        @Override public boolean isReset() { return false; }
        @Override public void addInfo(String s, Throwable throwable) {}
        @Override public void addWarn(String s, Throwable throwable) {}
        @Override public void addError(String s, Throwable throwable) {}

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }
}
