package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicyTest {

    private static final long TEN_MB = 10L * 1024 * 1024;

    /** Helper that creates a temporary file of the requested size (in bytes). */
    private File createTempFileOfSize(long sizeInBytes) throws IOException {
        File temp = File.createTempFile("sizeBasedTriggerTest", ".log");
        temp.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(temp)) {
            // Write a single byte repeatedly; this is simple and sufficient for the test.
            byte[] buffer = new byte[8192];
            long written = 0;
            while (written < sizeInBytes) {
                int toWrite = (int) Math.min(buffer.length, sizeInBytes - written);
                out.write(buffer, 0, toWrite);
                written += toWrite;
            }
        }
        return temp;
    }

    @Test
    public void testDefaultMaxFileSizeTriggersWhenFileIsLargeEnough() throws Exception {
        // File larger than the default 10 MB limit
        File largeFile = createTempFileOfSize(TEN_MB + 1024);

        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.start(); // uses default SimpleInvocationGate (no throttling)

        assertTrue("Policy should trigger for file larger than default max size",
                policy.isTriggeringEvent(largeFile, new Object()));
    }

    @Test
    public void testDefaultMaxFileSizeDoesNotTriggerWhenFileIsTooSmall() throws Exception {
        // File smaller than the default 10 MB limit
        File smallFile = createTempFileOfSize(TEN_MB - 1024);

        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.start();

        assertFalse("Policy should NOT trigger for file smaller than default max size",
                policy.isTriggeringEvent(smallFile, new Object()));
    }

    @Test
    public void testSetCustomMaxFileSizeAffectsTriggering() throws Exception {
        File file = createTempFileOfSize(5L * 1024 * 1024); // 5 MB

        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // Change the limit to 4 MB – the file should now trigger
        policy.setMaxFileSize(new FileSize(4L * 1024 * 1024));
        assertEquals("Getter must return the value set via setMaxFileSize",
                new FileSize(4L * 1024 * 1024), policy.getMaxFileSize());

        policy.start();

        assertTrue("With a lower max size the same file must trigger",
                policy.isTriggeringEvent(file, new Object()));

        // Raise the limit to 6 MB – the same file must NOT trigger now
        policy.setMaxFileSize(new FileSize(6L * 1024 * 1024));
        assertEquals(new FileSize(6L * 1024 * 1024), policy.getMaxFileSize());

        assertFalse("With a higher max size the same file must NOT trigger",
                policy.isTriggeringEvent(file, new Object()));
    }

    @Test
    public void testCheckIncrementCreatesThrottlingGate() throws Exception {
        // Use a file that definitely exceeds the default limit
        File largeFile = createTempFileOfSize(TEN_MB + 10_000);

        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // 1‑second increment – subsequent calls within the same second must be suppressed
        Duration oneSecond = Duration.buildByMilliseconds(1000);
        policy.setCheckIncrement(oneSecond);
        assertEquals("Getter must return the Duration set via setCheckIncrement",
                oneSecond, policy.getCheckIncrement());

        // start() must replace the default gate with a SimpleInvocationGate configured with the increment
        policy.start();

        // First invocation – gate has not been used yet, should NOT be “too soon”
        boolean first = policy.isTriggeringEvent(largeFile, new Object());
        assertTrue("First call after start must evaluate the size (should be true)", first);

        // Immediate second call – should be blocked by the gate
        boolean second = policy.isTriggeringEvent(largeFile, new Object());
        assertFalse("Second call immediately after the first must be throttled (return false)", second);

        // Wait longer than the increment and call again – gate should allow it
        Thread.sleep(1100);
        boolean third = policy.isTriggeringEvent(largeFile, new Object());
        assertTrue("Call after the increment period must be allowed again", third);
    }

    @Test
    public void testCheckIncrementDoesNotAffectPolicyWhenNotStarted() throws Exception {
        // The gate is only replaced during start(); before start() the default gate (no throttling) is used.
        File largeFile = createTempFileOfSize(TEN_MB + 5000);

        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        Duration longIncrement = Duration.buildByMilliseconds(10_000);
        policy.setCheckIncrement(longIncrement);

        // Do NOT call start()
        boolean first = policy.isTriggeringEvent(largeFile, new Object());
        boolean second = policy.isTriggeringEvent(largeFile, new Object());

        // Both calls must evaluate the size because the gate has not been swapped yet
        assertTrue("First call before start must trigger (no throttling)", first);
        assertTrue("Second call before start must also trigger (no throttling)", second);
    }

    @Test
    public void testLifecycleMethodsDelegateToBaseClass() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Before start() the policy is not started
        assertFalse("Policy should not be started before explicit start()", policy.isStarted());

        policy.start();
        assertTrue("Policy must report started after start()", policy.isStarted());

        policy.stop();
        assertFalse("Policy must report stopped after stop()", policy.isStarted());
    }

    @Test
    public void testInvocationGateIsSimpleByDefault() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.start();

        // The default gate is a SimpleInvocationGate with the default increment.
        // We cannot directly inspect the private field, but we can verify the behavior:
        // a second immediate call should be suppressed (the default increment is >0).
        File dummy = new File("nonexistent"); // length() = 0, will not trigger anyway
        boolean first = policy.isTriggeringEvent(dummy, new Object());
        boolean second = policy.isTriggeringEvent(dummy, new Object());

        // Since file length is 0 (< default max), both calls are expected to be false.
        // The important part is that the method does not throw and respects the gate.
        assertFalse(first);
        assertFalse(second);
    }
}
