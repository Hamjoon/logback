package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link RollingPolicyBase#start()}.
 */
public class RollingPolicyBase_start_6_SBTest {

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase}
     * required for instantiation in the test.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // no‑op for test
        }

        @Override
        public String getActiveFileName() {
            return null; // not used in this test
        }
    }

    @Test
    public void testStart() {
        // Arrange: create a mock parent appender and a dummy rolling policy
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);
        DummyRollingPolicy policy = new DummyRollingPolicy();
        policy.setParent(mockAppender);

        // Pre‑condition: the policy must not be started yet
        assertFalse("Policy should be not started before start()", policy.isStarted());

        // Act: invoke the method under test
        policy.start();

        // Assert: the policy reports it has been started
        assertTrue("Policy should be started after start()", policy.isStarted());
    }
}
