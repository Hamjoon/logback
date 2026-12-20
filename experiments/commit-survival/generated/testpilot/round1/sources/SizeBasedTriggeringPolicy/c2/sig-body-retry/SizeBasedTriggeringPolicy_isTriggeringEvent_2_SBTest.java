package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.time.Duration;

/**
 * Tests for {@link SizeBasedTriggeringPolicy#isTriggeringEvent(File, Object)}.
 * The test covers:
 * <ul>
 *   <li>normal operation when the file size is below the threshold</li>
 *   <li>normal operation when the file size meets/exceeds the threshold</li>
 *   <li>the early‑return path when the {@code InvocationGate} reports the call is too soon</li>
 * </ul>
 */
public class SizeBasedTriggeringPolicy_isTriggeringEvent_2_SBTest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // -----------------------------------------------------------------
        // 1. Set up a SizeBasedTriggeringPolicy with a 10‑byte threshold.
        // -----------------------------------------------------------------
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setMaxFileSize(new FileSize(10L)); // 10 bytes

        // Replace the default InvocationGate with a SimpleInvocationGate that never blocks.
        Field gateField = SizeBasedTriggeringPolicy.class.getDeclaredField("invocationGate");
        gateField.setAccessible(true);
        gateField.set(policy, new SimpleInvocationGate(Duration.ZERO));

        // -----------------------------------------------------------------
        // 2. Create a temporary file and write 5 bytes (below the limit).
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("sizeBasedPolicyTest", ".log");
        tempFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(new byte[5]); // 5 bytes
        }

        // Expect false because the file is smaller than the max size.
        assertFalse("File size < maxFileSize should not trigger rollover",
                policy.isTriggeringEvent(tempFile, null));

        // -----------------------------------------------------------------
        // 3. Append 6 more bytes (total 11 bytes, now >= maxFileSize).
        // -----------------------------------------------------------------
        try (FileOutputStream fos = new FileOutputStream(tempFile, true)) {
            fos.write(new byte[6]); // now total 11 bytes
        }

        // Expect true because the file size meets/exceeds the threshold.
        assertTrue("File size >= maxFileSize should trigger rollover",
                policy.isTriggeringEvent(tempFile, null));

        // -----------------------------------------------------------------
        // 4. Verify the early‑return path: replace the gate with a mock that
        //    always reports "too soon". The method must return false even
        //    though the file size is large enough.
        // -----------------------------------------------------------------
        ch.qos.logback.core.util.InvocationGate mockGate = org.mockito.Mockito.mock(ch.qos.logback.core.util.InvocationGate.class);
        org.mockito.Mockito.when(mockGate.isTooSoon(org.mockito.Mockito.anyLong())).thenReturn(true);
        gateField.set(policy, mockGate);

        // With the mock gate in place, the policy should refuse to trigger.
        assertFalse("InvocationGate.isTooSoon == true should suppress triggering",
                policy.isTriggeringEvent(tempFile, null));
    }
}
