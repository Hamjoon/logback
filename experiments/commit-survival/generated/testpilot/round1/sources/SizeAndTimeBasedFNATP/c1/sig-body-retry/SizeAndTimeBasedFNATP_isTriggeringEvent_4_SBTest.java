package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.DefaultInvocationGate;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicLong;
import java.lang.reflect.Field;

/**
 * Tests for {@link SizeAndTimeBasedFNATP#isTriggeringEvent(File, Object)}.
 * The test focuses on the size‑based triggering logic by forcing the
 * time‑based branch to be skipped (setting {@code atomicNextCheck} far
 * in the future). Two temporary files are created – one smaller than the
 * configured {@code maxFileSize} and one larger – and the method is
 * invoked for each. Expected results are asserted with JUnit.
 */
public class SizeAndTimeBasedFNATP_isTriggeringEvent_4_SBTest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare the SizeAndTimeBasedFNATP instance
        // -----------------------------------------------------------------
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        // a minimal context is sufficient for the test
        fnatp.setContext(new ch.qos.logback.core.ContextBase());

        // Configure a tiny max file size (10 bytes) to make the test fast
        fnatp.setMaxFileSize(new FileSize(10));

        // A file name pattern is required for the policy to start correctly.
        // The actual name does not matter for the size‑based test.
        fnatp.setFileNamePattern("test.log");

        // Initialise the policy (this validates the configuration and
        // prepares internal state such as the invocation gate).
        fnatp.start();

        // Force the time‑based branch to be bypassed by setting the next
        // check far in the future.
        Field atomicNextCheckField = SizeAndTimeBasedFNATP.class
                .getSuperclass()                     // TimeBasedFileNamingAndTriggeringPolicyBase
                .getDeclaredField("atomicNextCheck");
        atomicNextCheckField.setAccessible(true);
        AtomicLong atomicNextCheck = (AtomicLong) atomicNextCheckField.get(fnatp);
        atomicNextCheck.set(Long.MAX_VALUE);

        // -----------------------------------------------------------------
        // 2. Create temporary files: one below the limit, one above it
        // -----------------------------------------------------------------
        Path smallFilePath = Files.createTempFile("small", ".log");
        Path largeFilePath = Files.createTempFile("large", ".log");
        try {
            // small file – 5 bytes
            Files.write(smallFilePath, "12345".getBytes());
            // large file – 15 bytes
            Files.write(largeFilePath, "123456789012345".getBytes());

            File smallFile = smallFilePath.toFile();
            File largeFile = largeFilePath.toFile();

            // -----------------------------------------------------------------
            // 3. Verify size‑based triggering behaviour
            // -----------------------------------------------------------------
            // a) File smaller than maxFileSize → should NOT trigger
            assertFalse("File smaller than maxFileSize must not trigger rollover",
                    fnatp.isTriggeringEvent(smallFile, null));

            // b) File larger than maxFileSize → should trigger
            assertTrue("File larger than maxFileSize must trigger rollover",
                    fnatp.isTriggeringEvent(largeFile, null));
        } finally {
            // Clean up temporary files irrespective of test outcome
            Files.deleteIfExists(smallFilePath);
            Files.deleteIfExists(largeFilePath);
        }
    }
}
