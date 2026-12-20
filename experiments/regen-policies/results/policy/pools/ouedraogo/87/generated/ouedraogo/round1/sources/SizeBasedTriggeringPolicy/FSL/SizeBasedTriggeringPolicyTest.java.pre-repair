package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicyTest {

    /** Utility method to create a temporary file of exactly {@code size} bytes. */
    private File createTempFileOfSize(long size) throws IOException {
        File temp = File.createTempFile("sbpTest", ".log");
        temp.deleteOnExit();
        try (RandomAccessFile raf = new RandomAccessFile(temp, "rw")) {
            raf.setLength(size);
        }
        return temp;
    }

    /** Verify that the default max file size (10 MB) is used when none is set. */
    @Test
    public void defaultMaxFileSizeShouldNotTriggerForSmallFile() throws IOException {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.start(); // initialise internal gate

        // 1 KB << default 10 MB
        File smallFile = createTempFileOfSize(1024);
        assertFalse("Policy must not trigger for a file smaller than the default max size",
                policy.isTriggeringEvent(smallFile, new Object()));
    }

    /** When the file size equals the configured max size, the policy must trigger. */
    @Test
    public void triggerWhenFileSizeEqualsConfiguredMax() throws IOException {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // set a tiny max size (10 bytes)
        policy.setMaxFileSize(new FileSize(10));
        policy.start();

        File tenBytes = createTempFileOfSize(10);
        assertTrue("Policy should trigger when file length equals the configured max size",
                policy.isTriggeringEvent(tenBytes, new Object()));
    }

    /** A file larger than the configured max size must also trigger. */
    @Test
    public void triggerWhenFileSizeExceedsConfiguredMax() throws IOException {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setMaxFileSize(FileSize.valueOf("1KB")); // 1024 bytes
        policy.start();

        File bigger = createTempFileOfSize(2048);
        assertTrue("Policy should trigger when file length exceeds the configured max size",
                policy.isTriggeringEvent(bigger, new Object()));
    }

    /** Verify getter / setter for maxFileSize work as expected. */
    @Test
    public void getSetMaxFileSizeRoundTrip() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        FileSize size = FileSize.valueOf("2MB");
        policy.setMaxFileSize(size);
        assertSame("Getter must return the same FileSize instance that was set", size, policy.getMaxFileSize());
    }

    /** Verify getter / setter for checkIncrement work as expected. */
    @Test
    public void getSetCheckIncrementRoundTrip() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        Duration inc = Duration.buildByMilliseconds(500);
        policy.setCheckIncrement(inc);
        assertSame("Getter must return the same Duration instance that was set", inc, policy.getCheckIncrement());
    }

    /**
     * When a {@code checkIncrement} is supplied, the policy should honour the
     * {@link SimpleInvocationGate} semantics: the first call may trigger, a
     * second call made at the same logical time must be suppressed, and a call
     * after the increment has elapsed may trigger again.
     */
    @Test
    public void invocationGateRespectsCheckIncrement() throws IOException, InterruptedException {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // Use a very small increment (1 ms) so the test stays fast
        Duration increment = Duration.buildByMilliseconds(1);
        policy.setCheckIncrement(increment);
        policy.start();

        // Ensure the file is large enough to satisfy the size condition
        policy.setMaxFileSize(new FileSize(1)); // 1 byte
        File bigFile = createTempFileOfSize(10);

        // First call – gate not yet engaged → should return true
        assertTrue("First invocation should be allowed by the gate", policy.isTriggeringEvent(bigFile, new Object()));

        // Second call immediately – still within the 1 ms window → should be blocked
        assertFalse("Second invocation should be blocked by the gate", policy.isTriggeringEvent(bigFile, new Object()));

        // Wait for the increment to expire
        Thread.sleep(2);

        // Third call – gate window has passed → should be allowed again
        assertTrue("Invocation after the increment window should be allowed", policy.isTriggeringEvent(bigFile, new Object()));
    }

    /**
     * When no {@code checkIncrement} is configured the default {@link SimpleInvocationGate}
     * (which uses a zero‑duration increment) must never block the call.
     */
    @Test
    public void defaultInvocationGateNeverBlocks() throws IOException {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.start(); // default gate (no increment)

        // Make the size condition true
        policy.setMaxFileSize(new FileSize(1));
        File file = createTempFileOfSize(5);

        // Call several times – all must return true because the gate never blocks
        for (int i = 0; i < 3; i++) {
            assertTrue("Default gate must never block the call (iteration " + i + ")",
                    policy.isTriggeringEvent(file, new Object()));
        }
    }
}
