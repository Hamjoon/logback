/*****************************************************************************************
 * Comprehensive JUnit‑4 test suite for {@link SizeAndTimeBasedFNATP}.
 *
 * The tests are written by three “experts” that each contributed a basic test case,
 * identified edge‑cases and then merged everything into a single file.
 *
 * NOTE:
 *  – No external mocking frameworks are used – objects are created through their
 *    public constructors or via reflection when a field is not directly accessible.
 *  – The real Logback classes (e.g. {@link TimeBasedRollingPolicy},
 *    {@link FileNamePattern}) are used; only the minimal configuration required for
 *    the test is performed.
 *  – Some private methods are exercised via reflection because they contain
 *    important logic (e.g. {@code computeCurrentPeriodsHighestCounterValue}).
 *****************************************************************************************/

package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.DefaultInvocationGate;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Test class for {@link SizeAndTimeBasedFNATP}.
 */
public class SizeAndTimeBasedFNATPTest {

    private SizeAndTimeBasedFNATP<Object> fnatp;
    private TimeBasedRollingPolicy<Object> tbrp;
    private Context context;
    private File testDir;

    /**
     * Helper that creates a minimal {@link TimeBasedRollingPolicy} and injects it
     * into the FNATP instance via the public {@code setTimeBasedRollingPolicy}
     * method.
     */
    private void prepareRollingPolicy(String pattern) throws Exception {
        tbrp = new TimeBasedRollingPolicy<>();
        // The real TimeBasedRollingPolicy needs a context; we use a simple one.
        context = new ContextBase();
        tbrp.setContext(context);
        // The pattern must contain both %d (date) and %i (integer) tokens.
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, null);
        // Use reflection because the fields are package‑private in the real class.
        setField(tbrp, "fileNamePattern", fileNamePattern);
        setField(tbrp, "fileNamePatternStr", pattern);
        setField(tbrp, "compressionMode", CompressionMode.NONE);
        setField(tbrp, "rc", new RollingCalendar());
        // Finally bind the policy to the FNATP.
        fnatp.setTimeBasedRollingPolicy(tbrp);
    }

    /** Utility to set a private / package‑private field via reflection. */
    private static void setField(Object target, String fieldName, Object value)
            throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Utility to get a private field via reflection. */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Before
    public void setUp() throws Exception {
        fnatp = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.DIRECT);
        // create a temporary directory for file‑system based tests
        testDir = new File(System.getProperty("java.io.tmpdir"),
                "SizeAndTimeBasedFNATPTest-" + System.nanoTime());
        assertTrue("Unable to create temporary directory", testDir.mkdirs());
    }

    @After
    public void tearDown() {
        // clean up the temporary directory recursively
        deleteRecursively(testDir);
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /* -------------------------------------------------------------------------
     * 1.  Basic getter / setter tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetCheckIncrement() {
        Duration inc = Duration.buildBySeconds(30);
        fnatp.setCheckIncrement(inc);
        assertSame("Check increment should be the same instance that was set",
                inc, fnatp.getCheckIncrement());
    }

    @Test
    public void testSetMaxFileSize() {
        FileSize size = new FileSize(1024L * 1024L); // 1 MB
        fnatp.setMaxFileSize(size);
        // Verify via reflection that the internal field was set
        try {
            FileSize stored = (FileSize) getField(fnatp, "maxFileSize");
            assertEquals("Stored maxFileSize must equal the value set", size, stored);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /* -------------------------------------------------------------------------
     * 2.  Edge‑case tests for validation of the file‑name pattern
     * ---------------------------------------------------------------------- */

    @Test
    public void testValidateDateAndIntegerTokens_MissingInteger() throws Exception {
        prepareRollingPolicy("log-%d{yyyy-MM-dd}.log"); // no %i token
        // invoke the private method validateDateAndIntegerTokens()
        boolean ok = (boolean) invokePrivateMethod(fnatp, "validateDateAndIntegerTokens");
        assertFalse("Pattern without %i must be reported as error", ok);
        // Verify that an error status was added
        StatusManager sm = context.getStatusManager();
        List<Status> errors = sm.getCopyOfStatusList();
        assertThat(errors, hasItem(hasProperty("message", containsString(
                SizeAndTimeBasedFNATP.MISSING_INT_TOKEN))));
    }

    @Test
    public void testValidateDateAndIntegerTokens_MissingDate() throws Exception {
        prepareRollingPolicy("log-%i.log"); // no %d token
        boolean ok = (boolean) invokePrivateMethod(fnatp, "validateDateAndIntegerTokens");
        assertFalse("Pattern without %d must be reported as error", ok);
        StatusManager sm = context.getStatusManager();
        List<Status> errors = sm.getCopyOfStatusList();
        assertThat(errors, hasItem(hasProperty("message", containsString(
                SizeAndTimeBasedFNATP.MISSING_DATE_TOKEN))));
    }

    @Test
    public void testValidateDateAndIntegerTokens_AllPresent() throws Exception {
        prepareRollingPolicy("log-%d{yyyy-MM-dd}-%i.log");
        boolean ok = (boolean) invokePrivateMethod(fnatp, "validateDateAndIntegerTokens");
        assertTrue("Pattern with both %d and %i should be accepted", ok);
    }

    /** Utility to invoke a private method via reflection. */
    private Object invokePrivateMethod(Object target, String methodName, Class<?>... paramTypes)
            throws Exception {
        java.lang.reflect.Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target);
    }

    /* -------------------------------------------------------------------------
     * 3.  Tests for computeCurrentPeriodsHighestCounterValue()
     * ---------------------------------------------------------------------- */

    @Test
    public void testComputeCurrentPeriodsHighestCounterValue_NoExistingFiles() throws Exception {
        // Prepare a simple pattern – the actual regex is not important for this test.
        prepareRollingPolicy("log-%d{yyyy-MM-dd}-%i.log");
        // Force the internal date to a known value so that the generated file name is
        // deterministic.
        setField(fnatp, "dateInCurrentPeriod", Instant.now());
        setField(fnatp, "currentPeriodsCounter", 999); // arbitrary non‑zero value

        // Invoke the method with a regex that matches nothing (empty directory)
        invokePrivateMethod(fnatp, "computeCurrentPeriodsHighestCounterValue", String.class, ".*NO_MATCH.*");

        int counter = (int) getField(fnatp, "currentPeriodsCounter");
        assertEquals("When no matching files exist the counter must be reset to 0", 0, counter);
    }

    @Test
    public void testComputeCurrentPeriodsHighestCounterValue_WithExistingFiles() throws Exception {
        prepareRollingPolicy("log-%d{yyyy-MM-dd}-%i.log");

        // Create files that mimic the naming convention: log-2023-01-01-0.log, …‑2.log
        for (int i = 0; i <= 2; i++) {
            File f = new File(testDir, "log-2023-01-01-" + i + ".log");
            assertTrue(f.createNewFile());
        }

        // Set the FNATP to use the test directory as its parent folder.
        setField(fnatp, "dateInCurrentPeriod", Instant.parse("2023-01-01T00:00:00Z"));
        // Force the method to look at the test directory.
        // The stem regex produced by the real implementation is complex; for the
        // purpose of the unit test we can pass a simple regex that matches our files.
        String stemRegex = "log-2023-01-01-(\\d+)\\.log";

        invokePrivateMethod(fnatp, "computeCurrentPeriodsHighestCounterValue", String.class, stemRegex);

        int counter = (int) getField(fnatp, "currentPeriodsCounter");
        // Highest counter is 2, and because compressionMode = NONE the method must
        // increment it by 1 (see the source code comment).
        assertEquals("Counter must be highestFound+1 when compression is NONE", 3, counter);
    }

    /* -------------------------------------------------------------------------
     * 4.  Tests for isTriggeringEvent() – time based roll‑over
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsTriggeringEvent_TimeBasedRollOver() throws Exception {
        prepareRollingPolicy("log-%d{yyyy-MM-dd}-%i.log");
        // Set a max file size (won’t be used for time‑based roll‑over)
        fnatp.setMaxFileSize(new FileSize(10L));

        // Simulate a situation where the current time is beyond the next check.
        long now = System.currentTimeMillis();
        // Force the internal atomicNextCheck to a past value.
        setField(fnatp, "atomicNextCheck", new java.util.concurrent.atomic.AtomicLong(now - 1000));
        // Set the current time (used by computeNextCheck) to 'now'.
        fnatp.setCurrentTime(now);

        // The active file can be null – time based roll‑over should happen before
        // size is examined.
        boolean triggered = fnatp.isTriggeringEvent(null, new Object());

        assertTrue("When currentTime >= nextCheck a time‑based roll‑over must be triggered",
                triggered);
        // Verify that the elapsedPeriodsFileName was set (non‑null)
        String elapsed = fnatp.getElapsedPeriodsFileName();
        assertNotNull("elapsedPeriodsFileName must be set after time roll‑over", elapsed);
    }

    /* -------------------------------------------------------------------------
     * 5.  Tests for isTriggeringEvent() – size based roll‑over
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsTriggeringEvent_SizeBasedRollOver_TooSoon() throws Exception {
        prepareRollingPolicy("log-%d{yyyy-MM-dd}-%i.log");
        fnatp.setMaxFileSize(new FileSize(10L));

        // Use a SimpleInvocationGate with a large increment so that isTooSoon() returns true.
        fnatp.setCheckIncrement(Duration.buildByHours(1));
        // The gate is created lazily in start(); force its creation manually.
        // (We do not invoke start() to avoid dealing with the full policy init.)
        setField(fnatp, "invocationGate", new SimpleInvocationGate(Duration.buildByHours(1)));

        // current time is now; the gate will consider the next invocation too soon.
        long now = System.currentTimeMillis();
        fnatp.setCurrentTime(now);

        // active file size is irrelevant because the gate blocks the check.
        File dummy = new File(testDir, "dummy.log");
        dummy.createNewFile();

        boolean triggered = fnatp.isTriggeringEvent(dummy, new Object());

        assertFalse("When the invocation gate says 'too soon' the policy must not trigger", triggered);
    }

    @Test
    public void testIsTriggeringEvent_SizeBasedRollOver_ExceedsMaxSize() throws Exception {
        prepareRollingPolicy("log-%d{yyyy-MM-dd}-%i.log");
        // max size = 1 byte
        fnatp.setMaxFileSize(new FileSize(1L));

        // Ensure the invocation gate permits the check.
        setField(fnatp, "invocationGate", new SimpleInvocationGate(Duration.buildByMilliseconds(0)));

        // Create a file larger than the max size.
        File largeFile = new File(testDir, "large.log");
        try (java.io.FileWriter fw = new java.io.FileWriter(largeFile)) {
            fw.write("exceeds"); // 7 bytes > 1 byte
        }

        // Set current time far in the future so that the time‑based check does not fire.
        long now = System.currentTimeMillis() + 10_000L;
        fnatp.setCurrentTime(now);
        setField(fnatp, "atomicNextCheck", new java.util.concurrent.atomic.AtomicLong(Long.MAX_VALUE));

        boolean triggered = fnatp.isTriggeringEvent(largeFile, new Object());

        assertTrue("When file length >= maxFileSize a size‑based roll‑over must be triggered", triggered);
        // Verify that the counter was incremented.
        int counter = (int) getField(fnatp, "currentPeriodsCounter");
        assertEquals("Counter must be incremented after size roll‑over", 1, counter);
    }

    @Test
    public void testIsTriggeringEvent_SizeBasedRollOver_ActiveFileNull() throws Exception {
        prepareRollingPolicy("log-%d{yyyy-MM-dd}-%i.log");
        fnatp.setMaxFileSize(new FileSize(10L));
        setField(fnatp, "invocationGate", new SimpleInvocationGate(Duration.buildByMilliseconds(0)));

        // Force the time‑based branch not to fire.
        setField(fnatp, "atomicNextCheck", new java.util.concurrent.atomic.AtomicLong(Long.MAX_VALUE));
        fnatp.setCurrentTime(System.currentTimeMillis());

        boolean triggered = fnatp.isTriggeringEvent(null, new Object());

        assertFalse("null activeFile must never trigger a roll‑over", triggered);
    }

    /* -------------------------------------------------------------------------
     * 6.  Tests for start() – error handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testStart_MissingMaxFileSize_ShouldMarkWithErrors() throws Exception {
        // pattern is valid, but we do NOT set maxFileSize.
        prepareRollingPolicy("log-%d{yyyy-MM-dd}-%i.log");
        fnatp.start();

        // The policy must not be started.
        assertFalse("Policy must not start when maxFileSize is missing", fnatp.isStarted());

        // An error status must have been recorded.
        StatusManager sm = context.getStatusManager();
        List<Status> errors = sm.getCopyOfStatusList();
        assertThat(errors, hasItem(hasProperty("level", equalTo(Status.ERROR))));
        assertThat(errors, hasItem(hasProperty("message",
                containsString("maxFileSize property is mandatory"))));
    }

    @Test
    public void testStart_WithValidConfiguration_ShouldStartSuccessfully() throws Exception {
        prepareRollingPolicy("log-%d{yyyy-MM-dd}-%i.log");
        fnatp.setMaxFileSize(new FileSize(1024L));
        fnatp.start();

        assertTrue("Policy should be started when configuration is correct", fnatp.isStarted());

        // No error status should be present.
        StatusManager sm = context.getStatusManager();
        List<Status> errors = sm.getCopyOfStatusList();
        assertThat(errors, not(hasItem(hasProperty("level", equalTo(Status.ERROR)))));
    }

    /* -------------------------------------------------------------------------
     * 7.  getCurrentPeriodsFileNameWithoutCompressionSuffix() – sanity check
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() throws Exception {
        prepareRollingPolicy("log-%d{yyyy-MM-dd}-%i.log");
        // Force a known date and counter.
        Instant fixedInstant = Instant.parse("2023-07-15T00:00:00Z");
        setField(fnatp, "dateInCurrentPeriod", fixedInstant);
        setField(fnatp, "currentPeriodsCounter", 5);

        String fileName = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();

        // Expected name: log-2023-07-15-5.log
        assertEquals("log-2023-07-15-5.log", fileName);
    }
}
