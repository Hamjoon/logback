package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link RollingPolicyBase#isStarted()} method.
 */
public class RollingPolicyBase_isStarted_5_SBTest {

    @Test
    public void testIsStarted() {
        // Create a concrete instance of the abstract RollingPolicyBase
        RollingPolicyBase rp = new RollingPolicyBase() {
            @Override
            public void rollover() {
                // No‑op for the test
            }

            @Override
            public void setParent(FileAppender<?> parent) {
                super.setParent(parent);
            }

            @Override
            public FileAppender<?> getParent() {
                return super.getParent();
            }
        };

        // Initially the policy must not be started
        assertFalse("Policy should not be started before start()", rp.isStarted());

        // Provide a mock parent appender – RollingPolicyBase.start() requires a non‑null parent
        FileAppender<?> mockAppender = Mockito.mock(FileAppender.class);
        rp.setParent(mockAppender);

        // Start the policy
        rp.start();

        // After a successful start the flag must be true
        assertTrue("Policy should be started after start()", rp.isStarted());
    }
}
