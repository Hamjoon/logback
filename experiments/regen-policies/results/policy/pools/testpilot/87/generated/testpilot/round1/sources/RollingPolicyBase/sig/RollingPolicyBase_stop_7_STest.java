package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RollingPolicyBase_stop_7_STest {

    /**
     * A minimal concrete implementation of {@link RollingPolicyBase} so that we can
     * instantiate it and exercise the {@code stop()} method.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // no‑op for the test
        }

        @Override
        public void setParent(FileAppender<?> parent) {
            // no‑op for the test
        }

        @Override
        public FileAppender<?> getParent() {
            return null;
        }
    }

    @Test
    public void testStop() {
        // Arrange – create a RollingPolicyBase instance and inject a mock FileNamePattern
        TestRollingPolicy policy = new TestRollingPolicy();

        // Mock the FileNamePattern – we only care that its stop() method is invoked
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        // The mock must behave like a ContextAware component; stop() is defined in the
        // LifeCycle interface which FileNamePattern implements, so a simple mock suffices.
        policy.setFileNamePattern(mockPattern);

        // Start the policy so that it is in the "started" state before we call stop()
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Act – invoke the method under test
        policy.stop();

        // Assert – the policy should no longer be started
        assertFalse("Policy should be stopped after stop()", policy.isStarted());

        // Verify that the injected FileNamePattern's stop() method was called exactly once
        verify(mockPattern, times(1)).stop();
    }
}
