package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.InvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Tests for {@link SizeBasedTriggeringPolicy#isTriggeringEvent(File, Object)}.
 * The test verifies both the size‑based trigger and the invocation‑gate
 * short‑circuit behaviour.
 */
public class SizeBasedTriggeringPolicy_isTriggeringEvent_2_SBTest {

    @Test
    public void testIsTriggeringEvent() throws IOException {
        // --------------------------------------------------------------------
        // 1. Prepare a temporary file whose size is larger than the configured
        //    maxFileSize (10 bytes). The file will contain 20 bytes.
        // --------------------------------------------------------------------
        File tempFile = File.createTempFile("sizeBasedTrigger", ".log");
        tempFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            byte[] data = new byte[20]; // 20 bytes > 10‑byte threshold
            fos.write(data);
        }

        // --------------------------------------------------------------------
        // 2. Policy where the invocation gate says "not too soon" → size check
        //    should decide the result.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        InvocationGate gateAllow = Mockito.mock(InvocationGate.class);
        Mockito.when(gateAllow.isTooSoon(Mockito.anyLong())).thenReturn(false);

        SizeBasedTriggeringPolicy<Object> policyAllow = new SizeBasedTriggeringPolicy<>();
        policyAllow.setMaxFileSize(new FileSize(10L)); // 10‑byte threshold
        policyAllow.setInvocationGate(gateAllow);
        policyAllow.start(); // initialise internal state if needed

        boolean resultAllow = policyAllow.isTriggeringEvent(tempFile, new Object());
        assertTrue("Policy should trigger when file size exceeds max and gate allows", resultAllow);

        // --------------------------------------------------------------------
        // 3. Policy where the invocation gate says "too soon" → should never
        //    trigger, even though the file is oversized.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        InvocationGate gateReject = Mockito.mock(InvocationGate.class);
        Mockito.when(gateReject.isTooSoon(Mockito.anyLong())).thenReturn(true);

        SizeBasedTriggeringPolicy<Object> policyReject = new SizeBasedTriggeringPolicy<>();
        policyReject.setMaxFileSize(new FileSize(10L));
        policyReject.setInvocationGate(gateReject);
        policyReject.start();

        boolean resultReject = policyReject.isTriggeringEvent(tempFile, new Object());
        assertFalse("Policy must not trigger when invocation gate reports too soon", resultReject);
    }
}
