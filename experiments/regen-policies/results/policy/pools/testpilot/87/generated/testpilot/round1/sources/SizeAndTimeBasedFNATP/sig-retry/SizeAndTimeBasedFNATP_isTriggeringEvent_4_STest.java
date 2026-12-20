package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.helper.TimeBasedTriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Tests for {@link SizeAndTimeBasedFNATP#isTriggeringEvent(File, Object)}.
 * The test covers the three logical branches:
 * <ul>
 *   <li>size exceeds the configured maxFileSize → true</li>
 *   <li>size does not exceed maxFileSize but the delegated time‑based policy triggers → true</li>
 *   <li>neither size nor time policy trigger → false</li>
 * </ul>
 */
public class SizeAndTimeBasedFNATP_isTriggeringEvent_4_STest {

    @Test
    public void testIsTriggeringEvent() throws IOException {
        // -----------------------------------------------------------------
        // Prepare a SizeAndTimeBasedFNATP instance with a max file size of 10 bytes
        // -----------------------------------------------------------------
        SizeAndTimeBasedFNATP<Object> policy = new SizeAndTimeBasedFNATP<>();
        policy.setMaxFileSize(new FileSize(10L));

        // Mock the delegated TimeBasedTriggeringPolicy
        @SuppressWarnings("unchecked")
        TimeBasedTriggeringPolicy<Object> timePolicy = Mockito.mock(TimeBasedTriggeringPolicy.class);
        // First call (large file) → false, second call (small file) → true, third call (small file) → false
        Mockito.when(timePolicy.isTriggeringEvent(Mockito.any(File.class), Mockito.any()))
                .thenReturn(false, true, false);
        policy.setTimeBasedTriggeringPolicy(timePolicy);

        // -----------------------------------------------------------------
        // Create a temporary file larger than the max size (20 bytes)
        // -----------------------------------------------------------------
        File largeFile = File.createTempFile("large", ".log");
        try (FileOutputStream fos = new FileOutputStream(largeFile)) {
            fos.write(new byte[20]); // 20 bytes
        }

        // -----------------------------------------------------------------
        // Create a temporary file smaller than the max size (5 bytes)
        // -----------------------------------------------------------------
        File smallFile = File.createTempFile("small", ".log");
        try (FileOutputStream fos = new FileOutputStream(smallFile)) {
            fos.write(new byte[5]); // 5 bytes
        }

        // -----------------------------------------------------------------
        // 1. Size exceeds maxFileSize → should trigger regardless of time policy
        // -----------------------------------------------------------------
        assertTrue("Large file should trigger because it exceeds maxFileSize",
                policy.isTriggeringEvent(largeFile, new Object()));

        // -----------------------------------------------------------------
        // 2. Size below maxFileSize but time policy returns true → should trigger
        // -----------------------------------------------------------------
        assertTrue("Small file should trigger because time policy signals trigger",
                policy.isTriggeringEvent(smallFile, new Object()));

        // -----------------------------------------------------------------
        // 3. Neither size nor time policy trigger → should not trigger
        // -----------------------------------------------------------------
        assertFalse("Small file should not trigger when both size and time policy are false",
                policy.isTriggeringEvent(smallFile, new Object()));

        // Clean up temporary files
        largeFile.delete();
        smallFile.delete();
    }
}
