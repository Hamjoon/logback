/*****************************************************************************************
 *  JUnit‑4 test suite for {@link ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP}
 *
 *  The tests are written without any external mocking framework – only concrete helper
 *  classes that extend the library’s abstract types are used.  Reflection is employed
 *  where a protected field must be initialised (e.g. the {@code tbrp} reference in the
 *  base class).  The suite covers:
 *
 *   1. Extraction of public API.
 *   2. Basic behaviour of each public method.
 *   3. Edge‑case and error‑handling scenarios (null arguments, size thresholds,
 *      missing configuration, etc.).
 *   4. Interaction of the size‑based trigger with the {@link InvocationGate}.
 *
 *  All tests run on JDK 8+ and require only the classes listed in the problem
 *  statement.
 *****************************************************************************************/

package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.FileNamePattern;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.util.DefaultInvocationGate;
import ch.qos.logback.core.util.DefaultInvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Helper {@code Context} implementation – a no‑op stub sufficient for the
 * {@link ContextAwareBase} super‑class.
 */
class NoOpContext implements Context {
    @Override public String getName() { return "noOp"; }
    @Override public void setName(String name) {}
    @Override public StatusManager getStatusManager() { return null; }
    @Override public void addStatus(Status status) {}
    @Override public void addInfo(String msg) {}
    @Override public void addInfo(String msg, Throwable ex) {}
    @Override public void addWarn(String msg) {}
    @Override public void addWarn(String msg, Throwable ex) {}
    @Override public void addError(String msg) {}
    @Override public void addError(String msg, Throwable ex) {}
    @Override public Object getObject(String key) { return null; }
    @Override public Object putObject(String key, Object value) { return null; }
}

/**
 * Minimal concrete {@code FileNamePattern} that satisfies the token checks
 * performed in {@code SizeAndTimeBasedFNATP.start()}.
 */
class DummyFileNamePattern extends FileNamePattern {
    DummyFileNamePattern(String pattern) {
        super(pattern);
    }

    // The real implementation returns converters; we merely return non‑null
    // placeholders so that validation succeeds.
    @Override public Object getIntegerTokenConverter() { return new Object(); }
    @Override public Object getPrimaryDateTokenConverter() { return new Object(); }

    @Override public String toRegexForFixedDate(Instant instant) {
        // a simple regex that would match any file name – sufficient for the test
        return ".*";
    }

    @Override public String convertMultipleArguments(Instant instant, int counter) {
        // produce a deterministic file name used by the tests
        return "log-" + counter + ".txt";
    }
}

/**
 * Minimal concrete {@code TimeBasedRollingPolicy}.  Only the fields accessed
 * by {@code SizeAndTimeBasedFNATP} are initialised.
 */
class DummyTimeBasedRollingPolicy<E> extends TimeBasedRollingPolicy<E> {

    // public for test initialisation
    FileNamePattern fileNamePattern;
    FileNamePattern fileNamePatternWithoutCompSuffix;
    String fileNamePatternStr = "%d{yyyy-MM-dd}.%i.log";
    CompressionMode compressionMode = CompressionMode.NONE;

    DummyTimeBasedRollingPolicy() {
        // required by the super class – a no‑op context is sufficient
        setContext(new NoOpContext());
    }

    @Override public FileNamePattern getFileNamePattern() { return fileNamePattern; }
    @Override public FileNamePattern getFileNamePatternWithoutCompSuffix() { return fileNamePatternWithoutCompSuffix; }
    @Override public String getFileNamePatternStr() { return fileNamePatternStr; }
    @Override public CompressionMode getCompressionMode() { return compressionMode; }
    @Override public String getParentsRawFileProperty() { return null; }
}

/**
 * Test suite for {@link SizeAndTimeBasedFNATP}.
 */
public class SizeAndTimeBasedFNATPTest {

    private SizeAndTimeBasedFNATP<Object> fnatp;
    private DummyTimeBasedRollingPolicy<Object> tbrp;

    /**
     * Initialise a fresh FNATP instance before each test and wire it with a
     * dummy rolling policy that provides a valid {@code FileNamePattern}.
     */
    @Before
    public void setUp() throws Exception {
        fnatp = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.DIRECT);
        fnatp.setContext(new NoOpContext());

        // create and configure the dummy rolling policy
        tbrp = new DummyTimeBasedRollingPolicy<>();
        tbrp.fileNamePattern = new DummyFileNamePattern("%d{yyyy-MM-dd}.%i.log");
        tbrp.fileNamePatternWithoutCompSuffix = new DummyFileNamePattern("%d{yyyy-MM-dd}.%i.log");

        // inject the rolling policy into the FNATP (protected field in the base class)
        Field tbrpField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("tbrp");
        tbrpField.setAccessible(true);
        tbrpField.set(fnatp, tbrp);
    }

    /**
     * -------------------------------------------------------------------------
     * 1. PUBLIC API LISTING (as a comment – useful for documentation)
     * -------------------------------------------------------------------------
     *
     * public Duration getCheckIncrement()
     * public void setCheckIncrement(Duration checkIncrement)
     * public String getCurrentPeriodsFileNameWithoutCompressionSuffix()
     * public void setMaxFileSize(FileSize aMaxFileSize)
     * public boolean isTriggeringEvent(File activeFile, Object event)
     *
     * (Inherited public methods from the super‑class are not re‑implemented here.)
     */

    // -------------------------------------------------------------------------
    // 2. BASIC FUNCTIONALITY TESTS
    // -------------------------------------------------------------------------

    @Test
    public void testSetAndGetCheckIncrement() {
        Duration d = Duration.buildByMilliseconds(500);
        fnatp.setCheckIncrement(d);
        assertSame("The getter must return the same instance set via the setter",
                d, fnatp.getCheckIncrement());
    }

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix_initialState() {
        // No explicit date has been set – the base class starts with the epoch.
        // The dummy FileNamePattern simply returns “log‑0.txt”.
        String fileName = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        assertEquals("log-0.txt", fileName);
    }

    @Test
    public void testSetMaxFileSize_andSizeBasedTrigger_trueWhenExceeded() throws Exception {
        fnatp.setMaxFileSize(new FileSize(10L)); // 10 bytes

        // Create a temporary file larger than 10 bytes
        File temp = File.createTempFile("logback-test", ".log");
        temp.deleteOnExit();
        // write 20 bytes
        java.nio.file.Files.write(temp.toPath(),
                new byte[20]);

        // Ensure the invocation gate will allow the check (no delay)
        Field gateField = SizeAndTimeBasedFNATP.class.getDeclaredField("invocationGate");
        gateField.setAccessible(true);
        gateField.set(fnatp, new SimpleInvocationGate(Duration.buildByMilliseconds(0)));

        // Simulate a triggering event – the event object itself is irrelevant
        boolean triggered = fnatp.isTriggeringEvent(temp, new Object());

        assertTrue("Size based trigger must fire when file size >= maxFileSize", triggered);
    }

    @Test
    public void testSizeBasedTrigger_falseWhenBelowThreshold() throws Exception {
        fnatp.setMaxFileSize(new FileSize(100L)); // 100 bytes

        File temp = File.createTempFile("logback-test", ".log");
        temp.deleteOnExit();
        // write 10 bytes
        java.nio.file.Files.write(temp.toPath(),
                new byte[10]);

        // Use a gate that never blocks
        Field gateField = SizeAndTimeBasedFNATP.class.getDeclaredField("invocationGate");
        gateField.setAccessible(true);
        gateField.set(fnatp, new SimpleInvocationGate(Duration.buildByMilliseconds(0)));

        boolean triggered = fnatp.isTriggeringEvent(temp, new Object());

        assertFalse("Size based trigger must NOT fire when file size < maxFileSize", triggered);
    }

    @Test
    public void testSizeBasedTrigger_falseWhenActiveFileIsNull() {
        fnatp.setMaxFileSize(new FileSize(1L));
        // Gate that permits checking
        Field gateField;
        try {
            gateField = SizeAndTimeBasedFNATP.class.getDeclaredField("invocationGate");
            gateField.setAccessible(true);
            gateField.set(fnatp, new SimpleInvocationGate(Duration.buildByMilliseconds(0)));
        } catch (Exception e) {
            fail("Reflection setup failed: " + e);
        }

        boolean triggered = fnatp.isTriggeringEvent(null, new Object());

        assertFalse("Trigger must be false when activeFile is null", triggered);
    }

    @Test
    public void testSizeBasedTrigger_falseWhenMaxFileSizeIsNull() throws Exception {
        // deliberately do NOT set maxFileSize
        File temp = File.createTempFile("logback-test", ".log");
        temp.deleteOnExit();
        java.nio.file.Files.write(temp.toPath(), new byte[10]);

        // Gate that permits checking
        Field gateField = SizeAndTimeBasedFNATP.class.getDeclaredField("invocationGate");
        gateField.setAccessible(true);
        gateField.set(fnatp, new SimpleInvocationGate(Duration.buildByMilliseconds(0)));

        boolean triggered = fnatp.isTriggeringEvent(temp, new Object());

        assertFalse("Trigger must be false when maxFileSize is null", triggered);
    }

    // -------------------------------------------------------------------------
    // 3. EDGE‑CASE / EXCEPTION SCENARIOS
    // -------------------------------------------------------------------------

    @Test
    public void testStart_failsWhenMaxFileSizeMissing() throws Exception {
        // Do NOT set maxFileSize – start() should record an error and NOT mark
        // the policy as started.
        fnatp.start();

        // The base class exposes the started flag via the protected field.
        Field startedField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("started");
        startedField.setAccessible(true);
        boolean started = (boolean) startedField.get(fnatp);
        assertFalse("Policy must not be started when maxFileSize is missing", started);
    }

    @Test
    public void testStart_warnsWhenUsageIsDirect() throws Exception {
        // Capture warnings by installing a simple Context that records them.
        class RecordingContext extends NoOpContext {
            int warnCount = 0;
            @Override public void addWarn(String msg) { warnCount++; }
        }
        RecordingContext ctx = new RecordingContext();
        fnatp.setContext(ctx);
        // provide a valid maxFileSize so that start can progress past that check
        fnatp.setMaxFileSize(new FileSize(1L));

        fnatp.start();

        assertThat("A deprecation warning should be emitted for DIRECT usage",
                ctx.warnCount, greaterThanOrEqualTo(1));
    }

    @Test
    public void testValidateDateAndIntegerTokens_missingIntegerToken() throws Exception {
        // Replace the dummy pattern with one that returns null for integer token
        DummyFileNamePattern brokenPattern = new DummyFileNamePattern("%d{yyyy-MM-dd}.log") {
            @Override public Object getIntegerTokenConverter() { return null; }
        };
        tbrp.fileNamePattern = brokenPattern;
        tbrp.fileNamePatternWithoutCompSuffix = brokenPattern;

        // set a valid maxFileSize so start() proceeds to token validation
        fnatp.setMaxFileSize(new FileSize(1L));
        fnatp.start();

        // after start(), the policy must not be error‑free
        Field errorFreeField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("errorFree");
        errorFreeField.setAccessible(true);
        boolean errorFree = (boolean) errorFreeField.get(fnatp);
        assertFalse("Policy should be in error state when integer token is missing", errorFree);
    }

    @Test
    public void testValidateDateAndIntegerTokens_missingDateToken() throws Exception {
        // Replace the dummy pattern with one that returns null for date token
        DummyFileNamePattern brokenPattern = new DummyFileNamePattern("%i.log") {
            @Override public Object getPrimaryDateTokenConverter() { return null; }
        };
        tbrp.fileNamePattern = brokenPattern;
        tbrp.fileNamePatternWithoutCompSuffix = brokenPattern;

        fnatp.setMaxFileSize(new FileSize(1L));
        fnatp.start();

        Field errorFreeField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("errorFree");
        errorFreeField.setAccessible(true);
        boolean errorFree = (boolean) errorFreeField.get(fnatp);
        assertFalse("Policy should be in error state when date token is missing", errorFree);
    }

    @Test
    public void testComputeCurrentPeriodsHighestCounterValue_whenNoFilesExist() throws Exception {
        // The method is package‑private; we invoke it via reflection.
        // Ensure the directory is empty.
        File tempDir = new File(System.getProperty("java.io.tmpdir"), "logback-test-" + System.nanoTime());
        assertTrue(tempDir.mkdir());
        tempDir.deleteOnExit();

        // Point the policy to a file inside the empty directory.
        // The stubbed getCurrentPeriodsFileNameWithoutCompressionSuffix() will
        // return a path that resides in the empty directory.
        Field currentFileNameField = SizeAndTimeBasedFNATP.class
                .getDeclaredField("currentPeriodsCounter");
        currentFileNameField.setAccessible(true);
        // reset counter to a non‑zero value to see it become zero
        currentFileNameField.setInt(fnatp, 5);

        // invoke computeCurrentPeriodsHighestCounterValue
        java.lang.reflect.Method method = SizeAndTimeBasedFNATP.class
                .getDeclaredMethod("computeCurrentPeriodsHighestCounterValue", String.class);
        method.setAccessible(true);
        method.invoke(fnatp, ".*"); // stemRegex not used by our stub

        int counterAfter = fnatp.currentPeriodsCounter;
        assertEquals("When no matching files exist the counter must be reset to 0",
                0, counterAfter);
    }

    // -------------------------------------------------------------------------
    // 4. INTEGRATION‑LIKE TEST: full trigger flow (time‑based rollover)
    // -------------------------------------------------------------------------

    @Test
    public void testIsTriggeringEvent_timeBasedRollover() throws Exception {
        // Configure a very short period so that the next check is already due.
        // The base class computes the next check based on the rolling calendar.
        // For simplicity we set the atomicNextCheck to a past timestamp.
        Field nextCheckField = SizeAndTimeBasedFNATP.class
                .getDeclaredField("atomicNextCheck");
        nextCheckField.setAccessible(true);
        java.util.concurrent.atomic.AtomicLong atomicNextCheck = (java.util.concurrent.atomic.AtomicLong) nextCheckField.get(fnatp);
        atomicNextCheck.set(System.currentTimeMillis() - 1000L); // already elapsed

        // No size‑based check is required – set a dummy maxFileSize
        fnatp.setMaxFileSize(new FileSize(1L));

        // The active file can be null because the time condition short‑circuits
        boolean triggered = fnatp.isTriggeringEvent(null, new Object());

        assertTrue("Time based rollover must trigger when current time >= next check", triggered);
    }
}
