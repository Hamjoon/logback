package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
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

        // -----------------------------------------------------------------
        // The abstract methods required by RollingPolicyBase are implemented
        // with trivial stubs because they are not exercised by this test.
        // -----------------------------------------------------------------
        @Override
        public String getActiveFileName() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNamePattern() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNamePatternWithoutCompressionSuffix() {
            return null;
        }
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
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz");

        // ----- act -----------------------------------------------------------
        policy.start();

        // ----- assert ---------------------------------------------------------
        // The policy should report that it has started successfully.
        assertTrue("Policy should be started", policy.isStarted());

        // The compression mode must be detected as GZIP because of the ".gz" suffix.
        CompressionMode mode = policy.getCompressionMode();
        assertNotNull("Compression mode should not be null", mode);
        assertEquals("Compression mode should be GZIP", "GZIP", mode.name());
    }
}
