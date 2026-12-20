package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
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
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Comprehensive JUnit‑4 test suite for {@link SizeAndTimeBasedFNATP}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct handling of mandatory properties (maxFileSize, tokens in the pattern)</li>
 *   <li>Behaviour of {@code start()}</li>
 *   <li>Size‑based triggering logic via {@code isTriggeringEvent}</li>
 *   <li>Interaction with {@code checkIncrement} (InvocationGate)</li>
 *   <li>File name generation via {@code getCurrentPeriodsFileNameWithoutCompressionSuffix()}</li>
 * </ul>
 *
 * The test deliberately creates real {@link TimeBasedRollingPolicy},
 * {@link FileNamePattern} and temporary files on disk – no mocks or
 * subclassing of Logback abstract classes/interfaces are used, as required.
 */
public class SizeAndTimeBasedFNATPTest {

    private static final String PATTERN = "%d{yyyy-MM-dd}.%i.log";
    private static final FileSize MAX_SIZE = FileSize.valueOf("10KB");
    private static final Duration CHECK_INCREMENT = Duration.buildBySeconds(5);

    private TimeBasedRollingPolicy<String> tbrp;
    private SizeAndTimeBasedFNATP<String> fnatp;
    private File tempDir;

    @Before
    public void setUp() throws IOException {
        // Create a temporary directory that will act as the log directory.
        tempDir = Files.createTempDirectory("logback-test").toFile();
        tempDir.deleteOnExit();

        // Initialise a real TimeBasedRollingPolicy instance.
        tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(new ContextBase());
        // The pattern contains both %d (date) and %i (integer) tokens.
        tbrp.setFileNamePattern(PATTERN);
        // Point the rolling policy to the temporary directory.
        tbrp.setFileNamePatternStr(PATTERN); // ensures the internal string is set
        tbrp.setParentsRawFileProperty(null); // no raw‑file property
        tbrp.setCompressionMode(CompressionMode.NONE);
        tbrp.setMaxHistory(7);
        tbrp.start();

        // Create the SizeAndTimeBasedFNATP instance.
        fnatp = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.DIRECT);
        fnatp.setContext(new ContextBase());
        fnatp.setTimeBasedRollingPolicy(tbrp);
        fnatp.setMaxFileSize(MAX_SIZE);
    }

    @After
    public void tearDown() {
        // Clean up temporary files.
        deleteRecursively(tempDir);
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /**
     * Helper to set a protected {@code AtomicLong} field via reflection.
     */
    private void setAtomicNextCheck(long value) throws Exception {
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("atomicNextCheck");
        f.setAccessible(true);
        AtomicLong atomic = (AtomicLong) f.get(fnatp);
        atomic.set(value);
    }

    /**
     * Helper to retrieve the protected {@code dateInCurrentPeriod} field.
     */
    private Instant getDateInCurrentPeriod() throws Exception {
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("dateInCurrentPeriod");
        f.setAccessible(true);
        return (Instant) f.get(fnatp);
    }

    /**
     * Verify that {@code start()} fails when the mandatory {@code maxFileSize}
     * property has not been set.
     */
    @Test
    public void testStartFailsWhenMaxFileSizeMissing() {
        SizeAndTimeBasedFNATP<String> faulty = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.DIRECT);
        faulty.setContext(new ContextBase());
        faulty.setTimeBasedRollingPolicy(tbrp);
        // Do NOT set maxFileSize.
        faulty.start();
        assertFalse("Policy should not be started when maxFileSize is missing", faulty.isStarted());
    }

    /**
     * Verify that {@code start()} fails when the file name pattern is missing
     * the integer token.
     */
    @Test
    public void testStartFailsWhenIntegerTokenMissing() {
        // Create a policy with a pattern that lacks %i.
        TimeBasedRollingPolicy<String> badPolicy = new TimeBasedRollingPolicy<>();
        badPolicy.setContext(new ContextBase());
        badPolicy.setFileNamePattern("%d{yyyy-MM-dd}.log"); // no %i token
        badPolicy.setFileNamePatternStr("%d{yyyy-MM-dd}.log");
        badPolicy.start();

        SizeAndTimeBasedFNATP<String> fn = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.DIRECT);
        fn.setContext(new ContextBase());
        fn.setTimeBasedRollingPolicy(badPolicy);
        fn.setMaxFileSize(MAX_SIZE);
        fn.start();

        assertFalse("Policy should not start when integer token is missing", fn.isStarted());
    }

    /**
     * Normal start – all required properties are present.
     */
    @Test
    public void testSuccessfulStart() {
        fnatp.start();
        assertTrue("Policy should be started successfully", fnatp.isStarted());

        // After start, the generated file name should contain the date and counter 0.
        String currentFileName = fnatp.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        assertNotNull("Current file name must not be null after start", currentFileName);
        assertTrue("File name should end with .log", currentFileName.endsWith(".log"));
        assertTrue("File name should contain a numeric counter (0)", currentFileName.contains(".0.log"));
    }

    /**
     * Size‑based triggering: when the active file exceeds {@code maxFileSize}
     * the method should return {@code true}.
     */
    @Test
    public void testSizeBasedTriggeringTrue() throws Exception {
        fnatp.start();

        // Ensure the time‑based check will never fire during this test.
        setAtomicNextCheck(Long.MAX_VALUE);

        // Create a temporary file larger than the configured max size (10KB).
        File largeFile = new File(tempDir, "large.log");
        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(largeFile)) {
            byte[] data = new byte[20 * 1024]; // 20 KB
            fos.write(data);
        }
        assertTrue("Test file must be larger than the maxFileSize", largeFile.length() > MAX_SIZE.getSize());

        boolean triggered = fnatp.isTriggeringEvent(largeFile, null);
        assertTrue("Size based triggering should return true when file exceeds max size", triggered);

        // Verify that the elapsed file name was set and contains the current date and counter 0.
        String elapsed = fnatp.getElapsedPeriodsFileName();
        assertNotNull("Elapsed file name must be set after triggering", elapsed);
        assertTrue("Elapsed file name should contain the original counter (0)", elapsed.contains(".0.log"));
    }

    /**
     * Size‑based triggering: when the active file is smaller than the limit
     * the method should return {@code false}.
     */
    @Test
    public void testSizeBasedTriggeringFalse() throws Exception {
        fnatp.start();
        setAtomicNextCheck(Long.MAX_VALUE);

        // Small file (5 KB) – below the 10 KB threshold.
        File smallFile = new File(tempDir, "small.log");
        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(smallFile)) {
            byte[] data = new byte[5 * 1024];
            fos.write(data);
        }
        assertTrue("Test file must be smaller than the maxFileSize", smallFile.length() < MAX_SIZE.getSize());

        boolean triggered = fnatp.isTriggeringEvent(smallFile, null);
        assertFalse("Size based triggering should return false for small files", triggered);
    }

    /**
     * Verify that the {@code checkIncrement} (InvocationGate) works:
     * the first call is suppressed because it is too soon, the second
     * call after the increment elapses triggers the rollover.
     */
    @Test
    public void testCheckIncrementGate() throws Exception {
        fnatp.setCheckIncrement(CHECK_INCREMENT);
        fnatp.start();
        setAtomicNextCheck(Long.MAX_VALUE);

        // Create a file larger than the max size.
        File largeFile = new File(tempDir, "gate.log");
        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(largeFile)) {
            fos.write(new byte[20 * 1024]); // 20 KB
        }

        // First call – should be suppressed by the gate.
        boolean first = fnatp.isTriggeringEvent(largeFile, null);
        assertFalse("First call should be suppressed by checkIncrement gate", first);

        // Advance the internal clock beyond the increment.
        long now = fnatp.getCurrentTime();
        fnatp.setCurrentTime(now + CHECK_INCREMENT.getMilliseconds() + 1);
        // Reset the atomic next check to stay in the future.
        setAtomicNextCheck(Long.MAX_VALUE);

        // Second call – now the gate allows the check.
        boolean second = fnatp.isTriggeringEvent(largeFile, null);
        assertTrue("Second call should trigger after checkIncrement elapsed", second);
    }

    /**
     * Ensure that {@code computeCurrentPeriodsHighestCounterValue} correctly
     * determines the highest existing counter and increments it when the
     * rolling policy has a compression mode other than NONE.
     */
    @Test
    public void testComputeCurrentPeriodsHighestCounterValueWithCompression() throws Exception {
        // Use a policy with compression so that the method adds 1.
        TimeBasedRollingPolicy<String> compPolicy = new TimeBasedRollingPolicy<>();
        compPolicy.setContext(new ContextBase());
        compPolicy.setFileNamePattern(PATTERN);
        compPolicy.setFileNamePatternStr(PATTERN);
        compPolicy.setCompressionMode(CompressionMode.GZ);
        compPolicy.start();

        SizeAndTimeBasedFNATP<String> fn = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.DIRECT);
        fn.setContext(new ContextBase());
        fn.setTimeBasedRollingPolicy(compPolicy);
        fn.setMaxFileSize(MAX_SIZE);
        fn.start();

        // Create two files that match the pattern: ...0.log.gz and ...1.log.gz
        // The file name pattern without compression suffix is "%d{yyyy-MM-dd}.%i.log"
        // The actual files on disk will have ".gz" appended by the compression mode.
        String datePart = Instant.now().toString().substring(0, 10); // yyyy‑MM‑dd approximation
        File file0 = new File(tempDir, datePart + ".0.log.gz");
        File file1 = new File(tempDir, datePart + ".1.log.gz");
        file0.createNewFile();
        file1.createNewFile();

        // Force recomputation of the counter via reflection.
        Field counterField = SizeAndTimeBasedFNATP.class.getDeclaredField("currentPeriodsCounter");
        counterField.setAccessible(true);
        // invoke the private method computeCurrentPeriodsHighestCounterValue
        java.lang.reflect.Method method = SizeAndTimeBasedFNATP.class
                .getDeclaredMethod("computeCurrentPeriodsHighestCounterValue", String.class);
        method.setAccessible(true);
        // Build the stem regex used by the method.
        String regex = compPolicy.fileNamePattern.toRegexForFixedDate(fn.getDateInCurrentPeriod());
        String stemRegex = FileFilterUtil.afterLastSlash(regex);
        method.invoke(fn, stemRegex);

        int counter = (int) counterField.get(fn);
        // Because compression mode is GZ, the method should have added 1.
        assertEquals("Counter should be highest existing + 1 due to compression", 2, counter);
    }

    /**
     * Helper to expose the protected {@code dateInCurrentPeriod} for the test above.
     */
    private Instant getDateInCurrentPeriodFromFNATP() throws Exception {
        Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("dateInCurrentPeriod");
        f.setAccessible(true);
        return (Instant) f.get(fnatp);
    }
}
