package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link RollingPolicyBase#start()}.
 */
public class RollingPolicyBase_start_7_STest {

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase} so that we can
     * instantiate it and invoke {@code start()}.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {
        // No additional behaviour required for this test.
    }

    @Test
    public void testStart() {
        // ----- arrange -------------------------------------------------------
        // Mock Logback context – only needed because RollingPolicyBase expects one.
        Context mockContext = Mockito.mock(Context.class);

        // Mock parent appender – RollingPolicyBase requires a non‑null parent.
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);

        // Create a concrete policy instance and wire it up.
        TestRollingPolicy policy = new TestRollingPolicy();
        policy.setContext(mockContext);
        policy.setParent(mockAppender);

        // Use a file name pattern that ends with ".gz" – this should trigger GZIP mode.
        FileNamePattern fnp = new FileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz", mockContext);
        policy.setFileNamePattern(fnp);

        // ----- act -----------------------------------------------------------
        policy.start();

        // ----- assert ---------------------------------------------------------
        // The policy should report that it has started successfully.
        assertTrue("Policy should be started", policy.isStarted());

        // The compression mode must be detected as GZIP because of the ".gz" suffix.
        assertEquals("Compression mode should be GZIP",
                CompressionMode.GZIP, policy.getCompressionMode());

        // No error should have been added to the context.
        Mockito.verify(mockContext, Mockito.never()).addError(Mockito.anyString());
    }
}
