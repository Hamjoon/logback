package ch.qos.logback.core.rolling;
import ch.qos.logback.core.util.SimpleInvocationGate;


import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATPTest {

    /**
     * Helper to set a protected or package‑private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Helper to get a protected or package‑private field via reflection.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Initialise the SizeAndTimeBasedFNATP instance so that
     * {@link SizeAndTimeBasedFNATP#isTriggeringEvent(File, Object)} can be exercised
     * without needing a fully configured {@link TimeBasedRollingPolicy}.
     *
     * @param fnap the policy instance to initialise
     * @throws Exception on reflection errors
     */
    private void initialisePolicy(SizeAndTimeBasedFNATP<Object> fnap) throws Exception {
        // atomicNextCheck – set to a far future value so the time‑based branch is not taken
        AtomicLong atomicNextCheck = new AtomicLong(Long.MAX_VALUE);
        setField(fnap, "atomicNextCheck", atomicNextCheck);

        // dateInCurrentPeriod – initialise to the current instant
        Instant now = Instant.now();
        setField(fnap, "dateInCurrentPeriod", now);

        // elapsedPeriodsFileName – make sure it starts as null
        setField(fnap, "elapsedPeriodsFileName", null);
    }

    @Test
    public void testSetAndGetCheckIncrement() {
        SizeAndTimeBasedFNATP<Object> fnap = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.DIRECT);
        Duration inc = Duration.buildBySeconds(10);
        fnap.setCheckIncrement(inc);
        assertEquals("The check increment that was set should be returned by getCheckIncrement()",
                inc, fnap.getCheckIncrement());
    }

    @Test
    public void testSizeBasedTriggerWhenFileExceedsMaxSize() throws Exception {
        SizeAndTimeBasedFNATP<Object> fnap = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.DIRECT);
        initialisePolicy(fnap);

        // Set a small maxFileSize (1 KB)
        fnap.setMaxFileSize(FileSize.valueOf("1KB"));

        // Use a SimpleInvocationGate with zero increment so isTooSoon() always returns false
        setField(fnap, "invocationGate", new SimpleInvocationGate(Duration.buildByMilliseconds(0)));

        // Create a temporary file of 2 KB (greater than maxFileSize)
        File tempFile = File.createTempFile("logback-test-", ".log");
        tempFile.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            byte[] data = new byte[2 * 1024];
            out.write(data);
        }

        // Verify that the triggering condition is true
        boolean triggered = fnap.isTriggeringEvent(tempFile, null);
        assertTrue("File larger than maxFileSize should trigger a rollover", triggered);

        // Verify that the elapsedPeriodsFileName has been populated
        String elapsed = (String) getField(fnap, "elapsedPeriodsFileName");
        assertNotNull("elapsedPeriodsFileName should be set after size based trigger", elapsed);
    }

    @Test
    public void testSizeBasedTriggerWhenFileBelowMaxSize() throws Exception {
        SizeAndTimeBasedFNATP<Object> fnap = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.DIRECT);
        initialisePolicy(fnap);

        // Set a maxFileSize of 10 KB
        fnap.setMaxFileSize(FileSize.valueOf("10KB"));
        setField(fnap, "invocationGate", new SimpleInvocationGate(Duration.buildByMilliseconds(0)));

        // Create a temporary file of 1 KB (smaller than maxFileSize)
        File tempFile = File.createTempFile("logback-test-", ".log");
        tempFile.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            byte[] data = new byte[1 * 1024];
            out.write(data);
        }

        boolean triggered = fnap.isTriggeringEvent(tempFile, null);
        assertFalse("File smaller than maxFileSize must not trigger a rollover", triggered);
    }

    @Test
    public void testSizeBasedTriggerWhenInvocationGateTooSoon() throws Exception {
        SizeAndTimeBasedFNATP<Object> fnap = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.DIRECT);
        initialisePolicy(fnap);

        // maxFileSize = 1 KB
        fnap.setMaxFileSize(FileSize.valueOf("1KB"));

        // SimpleInvocationGate with a 5‑second increment
        Duration fiveSec = Duration.buildBySeconds(5);
        SimpleInvocationGate gate = new SimpleInvocationGate(fiveSec);
        setField(fnap, "invocationGate", gate);

        // Create a temporary file larger than maxFileSize to force size check
        File tempFile = File.createTempFile("logback-test-", ".log");
        tempFile.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            byte[] data = new byte[2 * 1024];
            out.write(data);
        }

        // First call – gate allows the check (current time == 0)
        boolean first = fnap.isTriggeringEvent(tempFile, null);
        assertTrue("First size check should be allowed", first);

        // Second call – still within the 5‑second window, gate should block
        boolean second = fnap.isTriggeringEvent(tempFile, null);
        assertFalse("Second size check should be blocked by InvocationGate", second);
    }

    @Test
    public void testSizeBasedTriggerWhenMaxFileSizeNotSet() throws Exception {
        SizeAndTimeBasedFNATP<Object> fnap = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.DIRECT);
        initialisePolicy(fnap);

        // maxFileSize deliberately left null
        setField(fnap, "invocationGate", new SimpleInvocationGate(Duration.buildByMilliseconds(0)));

        // Create any temporary file (size does not matter)
        File tempFile = File.createTempFile("logback-test-", ".log");
        tempFile.deleteOnExit();

        boolean triggered = fnap.isTriggeringEvent(tempFile, null);
        assertFalse("When maxFileSize is not configured the policy must not trigger", triggered);
    }

    @Test
    public void testComputeCurrentPeriodsHighestCounterValueWhenNoMatchingFiles() throws Exception {
        SizeAndTimeBasedFNATP<Object> fnap = new SizeAndTimeBasedFNATP<>(SizeAndTimeBasedFNATP.Usage.DIRECT);

        // Ensure the instance has a known currentPeriodsCounter value before the call
        setField(fnap, "currentPeriodsCounter", 42);

        // Use a stemRegex that will not match any file (empty temporary directory)
        File emptyDir = new File(System.getProperty("java.io.tmpdir"), "logback-empty-" + System.nanoTime());
        assertTrue("Temporary directory must be created", emptyDir.mkdir());
        emptyDir.deleteOnExit();

        // The regex does not need to be a real regex for this test – we know there are no files.
        String stemRegex = "nonexistent.*";

        // Invoke the package‑private method via reflection
        fnap.computeCurrentPeriodsHighestCounterValue(stemRegex);

        int counter = (int) getField(fnap, "currentPeriodsCounter");
        assertEquals("When no matching files exist the counter must be reset to 0", 0, counter);
    }
}
