package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Duration;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_isTriggeringEvent_2_SBTest {

    @Test
    public void testIsTriggeringEvent() throws IOException {
        // ----- set‑up a policy that allows immediate evaluation -----
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setMaxFileSize(FileSize.valueOf("1KB"));               // threshold = 1024 bytes
        policy.setInvocationGate(new SimpleInvocationGate(Duration.ZERO)); // never “too soon”
        policy.start();

        // ----- file larger than the threshold (should trigger) -----
        File largeFile = File.createTempFile("large", ".log");
        writeBytes(largeFile, 2 * 1024); // 2 KB
        try {
            assertTrue("File larger than max size must trigger",
                    policy.isTriggeringEvent(largeFile, null));
        } finally {
            largeFile.delete();
        }

        // ----- file smaller than the threshold (must not trigger) -----
        File smallFile = File.createTempFile("small", ".log");
        writeBytes(smallFile, 512); // 512 B
        try {
            assertFalse("File smaller than max size must not trigger",
                    policy.isTriggeringEvent(smallFile, null));
        } finally {
            smallFile.delete();
        }

        // ----- now install a gate that blocks the call (even for a large file) -----
        policy.setInvocationGate(new SimpleInvocationGate(Duration.ofMillis(10_000L))); // 10 seconds “too soon”
        // Re‑use the large file (size 2 KB) – the gate should make the method return false
        File anotherLargeFile = File.createTempFile("anotherLarge", ".log");
        writeBytes(anotherLargeFile, 2 * 1024);
        try {
            assertFalse("InvocationGate should prevent triggering even when size exceeds limit",
                    policy.isTriggeringEvent(anotherLargeFile, null));
        } finally {
            anotherLargeFile.delete();
        }

        policy.stop();
    }

    /** Utility: writes exactly {@code length} zero bytes to {@code file}. */
    private static void writeBytes(File file, int length) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            byte[] buffer = new byte[1024];
            int remaining = length;
            while (remaining > 0) {
                int chunk = Math.min(buffer.length, remaining);
                fos.write(buffer, 0, chunk);
                remaining -= chunk;
            }
        }
    }
}
