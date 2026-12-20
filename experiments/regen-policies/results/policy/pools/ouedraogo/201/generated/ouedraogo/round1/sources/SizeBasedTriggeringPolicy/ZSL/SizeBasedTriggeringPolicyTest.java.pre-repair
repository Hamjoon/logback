package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicyTest {

    private File tempFile;

    /**
     * Helper that creates a temporary file of the requested size (in bytes).
     */
    private File createTempFileOfSize(long sizeInBytes) throws IOException {
        File f = File.createTempFile("sbtp-test-", ".log");
        try (FileOutputStream out = new FileOutputStream(f)) {
            // write `sizeInBytes` zero bytes
            byte[] buffer = new byte[8192];
            long remaining = sizeInBytes;
            while (remaining > 0) {
                int toWrite = (int) Math.min(buffer.length, remaining);
                out.write(buffer, 0, toWrite);
                remaining -= toWrite;
            }
        }
        return f;
    }

    @After
    public void cleanup() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    @Test
    public void testDefaultMaxFileSizeBehavior() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.start(); // uses default SimpleInvocationGate (no throttling)

        // file smaller than default max (10 MB)
        tempFile = createTempFileOfSize(1024 * 1024); // 1 MB
        assertFalse("File smaller than default max should NOT trigger",
                policy.isTriggeringEvent(tempFile, null));

        // file larger than default max
        tempFile.delete();
        tempFile = createTempFileOfSize(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE + 1);
        assertTrue("File larger than default max should trigger",
                policy.isTriggeringEvent(tempFile, null));
    }

    @Test
    public void testCustomMaxFileSize() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // set a very small max size (100 bytes)
        FileSize customSize = new FileSize(100);
        policy.setMaxFileSize(customSize);
        assertEquals("Getter should return the size we just set", customSize, policy.getMaxFileSize());

        policy.start();

        // file exactly 99 bytes -> no trigger
        tempFile = createTempFileOfSize(99);
        assertFalse("File smaller than custom max should NOT trigger",
                policy.isTriggeringEvent(tempFile, null));

        // file exactly 100 bytes -> should trigger because policy uses >=
        tempFile.delete();
        tempFile = createTempFileOfSize(100);
        assertTrue("File equal to custom max should trigger (>= condition)",
                policy.isTriggeringEvent(tempFile, null));
    }

    @Test
    public void testCheckIncrementThrottlesInvocations() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Use a tiny increment so the test runs quickly
        Duration increment = Duration.buildByMilliseconds(50);
        policy.setCheckIncrement(increment);
        assertEquals("CheckIncrement getter must return the value we set", increment, policy.getCheckIncrement());

        policy.start(); // this will replace the invocationGate with a SimpleInvocationGate(increment)

        // file larger than default max to guarantee size condition true
        tempFile = createTempFileOfSize(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE + 1);

        // First call – gate should allow it
        assertTrue("First call should be allowed (not too soon)", policy.isTriggeringEvent(tempFile, null));

        // Immediate second call – should be blocked by the gate
        assertFalse("Second call should be blocked by check increment", policy.isTriggeringEvent(tempFile, null));

        // Wait longer than the increment and call again – should be allowed
        Thread.sleep(70); // 70 ms > 50 ms increment
        assertTrue("After waiting, call should be allowed again", policy.isTriggeringEvent(tempFile, null));
    }

    @Test
    public void testStartWithoutCheckIncrementDoesNotThrottle() throws Exception {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // No checkIncrement is set (remains null)
        policy.start(); // should keep the default SimpleInvocationGate (no increment)

        // file larger than default max
        tempFile = createTempFileOfSize(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE + 1);

        // Call multiple times quickly – all should return true because gate does not throttle
        assertTrue("First call should trigger", policy.isTriggeringEvent(tempFile, null));
        assertTrue("Second call should also trigger (no throttling)", policy.isTriggeringEvent(tempFile, null));
        assertTrue("Third call should also trigger (no throttling)", policy.isTriggeringEvent(tempFile, null));
    }

    @Test
    public void testGettersAndSettersIndependence() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Verify default values
        assertNotNull("Default maxFileSize must not be null", policy.getMaxFileSize());
        assertNull("Default checkIncrement should be null", policy.getCheckIncrement());

        // Change both properties
        FileSize newSize = new FileSize(5 * 1024); // 5 KB
        Duration newInc = Duration.buildBySeconds(1);
        policy.setMaxFileSize(newSize);
        policy.setCheckIncrement(newInc);

        // Verify that getters reflect the changes
        assertEquals("Getter should return newly set maxFileSize", newSize, policy.getMaxFileSize());
        assertEquals("Getter should return newly set checkIncrement", newInc, policy.getCheckIncrement());

        // Ensure that calling start does not reset these values
        policy.start();
        assertEquals("maxFileSize should stay after start", newSize, policy.getMaxFileSize());
        assertEquals("checkIncrement should stay after start", newInc, policy.getCheckIncrement());
    }
}
