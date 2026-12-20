package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Fixed test for {@link RollingPolicyBase#stop()}.
 *
 * <p>The original test failed because {@code RollingPolicyBase} has several
 * abstract methods that were not implemented and because it expects a
 * {@code String} pattern rather than a {@code FileNamePattern} instance.
 * This version provides a minimal concrete subclass that implements the
 * required abstract methods and allows a mock {@code FileNamePattern}
 * to be injected.</p>
 */
public class RollingPolicyBase_stop_7_STest {

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase} for testing.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        /** Mocked {@link FileNamePattern} that will be returned by {@link #getFileNamePattern()}. */
        private FileNamePattern mockPattern;

        /** Allows the test to inject a mock {@code FileNamePattern}. */
        public void setFileNamePattern(FileNamePattern mockPattern) {
            this.mockPattern = mockPattern;
        }

        /* --------------------------------------------------------------------- */
        /* Implementation of abstract methods required by RollingPolicyBase.   */
        /* --------------------------------------------------------------------- */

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

        @Override
        public String getActiveFileName() {
            // not needed for this test
            return null;
        }

        /**
         * The original abstract method expects a {@code String}.  For the purpose
         * of this test we simply ignore the argument – the mock pattern is
         * injected via {@link #setFileNamePattern(FileNamePattern)}.
         */
        @Override
        public void setFileNamePattern(String fileNamePattern) {
            // no‑op – the test injects the mock directly
        }

        @Override
        public FileNamePattern getFileNamePattern() {
            return mockPattern;
        }
    }

    @Test
    public void testStop() {
        // Arrange – create a RollingPolicyBase instance and inject a mock FileNamePattern
        TestRollingPolicy policy = new TestRollingPolicy();

        // Provide a Context (required by the base class for lifecycle handling)
        policy.setContext(new ContextBase());

        // Mock the FileNamePattern – we only care that its stop() method is invoked
        FileNamePattern mockPattern = mock(FileNamePattern.class);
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
