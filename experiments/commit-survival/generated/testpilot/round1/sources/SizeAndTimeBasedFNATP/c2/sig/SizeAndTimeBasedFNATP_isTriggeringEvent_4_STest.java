package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Tests for {@link SizeAndTimeBasedFNATP#isTriggeringEvent(File, Object)}.
 */
public class SizeAndTimeBasedFNATP_isTriggeringEvent_4_STest {

    @Test
    public void testIsTriggeringEvent() throws IOException {
        // ----- set‑up a temporary file -------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();

        // Write 5 bytes – below the threshold we will set (10 bytes)
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(new byte[5]);
        }

        // ----- configure the SizeAndTimeBasedFNATP ------------------------------------
        SizeAndTimeBasedFNATP<Object> policy = new SizeAndTimeBasedFNATP<>();

        // a mock time‑based policy that never triggers on its own
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockTimePolicy =
                (TimeBasedFileNamingAndTriggeringPolicy<Object>) Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        Mockito.when(mockTimePolicy.isTriggeringEvent(Mockito.any(File.class), Mockito.isNull()))
                .thenReturn(false);

        policy.setContext(new ContextBase());
        policy.setMaxFileSize(new FileSize(10));               // 10 bytes threshold
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockTimePolicy);
        policy.start();                                        // initialise internal state

        // ----- first check: size below threshold → not triggering --------------------
        boolean firstResult = policy.isTriggeringEvent(tempFile, null);
        assertFalse("File size 5 < 10 should not trigger", firstResult);

        // ----- enlarge the file beyond the threshold ---------------------------------
        try (FileOutputStream fos = new FileOutputStream(tempFile, true)) {
            fos.write(new byte[6]); // total now 11 bytes (>10)
        }

        // ----- second check: size above threshold → triggering ------------------------
        boolean secondResult = policy.isTriggeringEvent(tempFile, null);
        assertTrue("File size 11 > 10 should trigger", secondResult);

        // clean up
        assertTrue("Temp file should be deletable", tempFile.delete());
    }
}
