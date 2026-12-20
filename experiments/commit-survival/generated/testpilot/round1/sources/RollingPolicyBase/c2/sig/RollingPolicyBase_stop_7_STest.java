package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#stop()}.
 */
public class RollingPolicyBase_stop_7_STest {

    @Test
    public void testStop() {
        // Mock a Logback context – the concrete implementation is not needed for this test.
        Context mockContext = Mockito.mock(Context.class);

        // Create a minimal concrete subclass of the abstract RollingPolicyBase.
        RollingPolicyBase policy = new RollingPolicyBase() {
            @Override
            public void rollover() {
                // no‑op for test
            }

            @Override
            public String getActiveFileName() {
                // no‑op for test
                return null;
            }
        };

        // Wire the mock context.
        policy.setContext(mockContext);

        // RollingPolicyBase.start() requires a file name pattern; provide a simple one.
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // Initially the policy must not be started.
        assertFalse("Policy should be stopped before start()", policy.isStarted());

        // Start the policy – this should set the internal started flag to true.
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Invoke stop() – the started flag must become false.
        policy.stop();
        assertFalse("Policy should be stopped after stop()", policy.isStarted());

        // Calling stop() again must leave the policy in the stopped state without error.
        policy.stop();
        assertFalse("Policy should remain stopped after a second stop()", policy.isStarted());
    }
}
