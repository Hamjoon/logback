package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link RollingPolicyBase#isStarted()} method.
 */
public class RollingPolicyBase_isStarted_5_STest {

    /**
     * A minimal concrete implementation of {@link RollingPolicyBase}
     * required for instantiation in the test.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // no‑op for testing
        }

        @Override
        public String getActiveFileName() {
            // not used in this test
            return null;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            // not used in this test
            return null;
        }
    }

    @Test
    public void testIsStarted() {
        // Create the policy instance
        DummyRollingPolicy policy = new DummyRollingPolicy();

        // Before any lifecycle call it must report not started
        assertFalse("Policy should not be started initially", policy.isStarted());

        // Provide the required context and parent (mocked – their behaviour is irrelevant here)
        Context mockContext = Mockito.mock(Context.class);
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);
        policy.setContext(mockContext);
        policy.setParent(mockAppender);

        // Start the policy – this should flip the internal started flag
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Stop the policy – the flag should be cleared again
        policy.stop();
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
