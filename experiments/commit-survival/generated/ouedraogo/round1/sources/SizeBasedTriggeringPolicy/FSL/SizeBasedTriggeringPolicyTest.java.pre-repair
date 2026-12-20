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

    /**
     * Helper that creates a temporary file of the requested size (in bytes) and
     * returns the {@link File} reference. The file is deleted on JVM exit.
     */
    private File createTempFileOfSize(long sizeInBytes) throws IOException {
        File temp = File.createTempFile("sbtp-test-", ".log");
        temp.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(temp)) {
            // write 'sizeInBytes' zero bytes
            byte[] buffer = new byte[8192];
            long remaining = sizeInBytes;
            while (remaining > 0) {
                int toWrite = (int) Math.min(buffer.length, remaining);
                fos.write(buffer, 0, toWrite);
                remaining -= toWrite;
            }
        }
        return temp;
    }

    @Test
    public void testDefaultMaxFileSize() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        assertEquals(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE,
                policy.getMaxFileSize().getSize());
    }

    @Test
    public void testSetAndGetMaxFileSize() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        FileSize fiveKB = FileSize.valueOf("5KB");
        policy.setMaxFileSize(fiveKB);
        assertSame(fiveKB, policy.getMaxFileSize());
        assertEquals(5 * FileSize.KB_COEFFICIENT, policy.getMaxFileSize().getSize());
    }

    @Test
    public void testIsTriggeringEventWhenFileExceedsSize() throws IOException {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // set a tiny max size (1 byte) to guarantee the condition is true
        policy.setMaxFileSize(new FileSize(1L));
        policy.start();

        File temp = createTempFileOfSize(10L); // 10 bytes > 1 byte
        boolean triggered = policy.isTriggeringEvent(temp, new Object());
        assertTrue("Policy should trigger when file size >= maxFileSize", triggered);
    }

    @Test
    public void testIsTriggeringEventWhenFileDoesNotExceedSize() throws IOException {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // set a max size larger than the file we will create
        policy.setMaxFileSize(new FileSize(1024L)); // 1 KiB
        policy.start();

        File temp = createTempFileOfSize(512L); // 512 bytes < 1 KiB
        boolean triggered = policy.isTriggeringEvent(temp, new Object());
        assertFalse("Policy should NOT trigger when file size < maxFileSize", triggered);
    }

    @Test
    public void testInvocationGateBlocksRapidCalls() throws IOException, InterruptedException {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Use a very small increment (10 ms) so the test runs quickly
        Duration tinyIncrement = Duration.buildByMilliseconds(10);
        policy.setCheckIncrement(tinyIncrement);
        policy.start(); // this will replace the default gate with a SimpleInvocationGate(tinyIncrement)

        // Force the size condition to be true
        policy.setMaxFileSize(new FileSize(1L)); // 1 byte
        File temp = createTempFileOfSize(5L); // 5 bytes > 1 byte

        // First call – gate has never been used, should allow triggering
        boolean first = policy.isTriggeringEvent(temp, new Object());
        assertTrue("First call should trigger (gate not too soon)", first);

        // Immediate second call – should be blocked by the gate
        boolean second = policy.isTriggeringEvent(temp, new Object());
        assertFalse("Second call should be blocked by InvocationGate (too soon)", second);

        // Wait longer than the increment and call again – should be allowed
        Thread.sleep(30); // > 10 ms increment
        boolean third = policy.isTriggeringEvent(temp, new Object());
        assertTrue("Third call after sleep should trigger again", third);
    }

    @Test
    public void testStartWithoutCheckIncrementUsesDefaultGate() throws IOException {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Do NOT set a checkIncrement; start should keep the default SimpleInvocationGate
        policy.start();

        // The default SimpleInvocationGate uses its own DEFAULT_INCREMENT (usually 0)
        // We verify that rapid successive calls are NOT throttled.
        policy.setMaxFileSize(new FileSize(1L));
        File temp = createTempFileOfSize(2L); // size > max

        boolean first = policy.isTriggeringEvent(temp, new Object());
        boolean second = policy.isTriggeringEvent(temp, new Object());

        // With the default gate (increment = 0) both calls should be allowed
        assertTrue("First call should trigger", first);
        assertTrue("Second call should also trigger when default increment is zero", second);
    }

    @Test
    public void testGetCheckIncrementAndSetCheckIncrement() {
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        assertNull("Initially, checkIncrement should be null", policy.getCheckIncrement());

        Duration oneSecond = Duration.buildBySeconds(1);
        policy.setCheckIncrement(oneSecond);
        assertSame(oneSecond, policy.getCheckIncrement());
    }
}
