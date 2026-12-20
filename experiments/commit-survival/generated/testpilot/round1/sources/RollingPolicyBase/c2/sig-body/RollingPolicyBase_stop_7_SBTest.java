package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link RollingPolicyBase#stop()} method.
 */
public class RollingPolicyBase_stop_7_SBTest {

    /**
     * Verifies that {@code stop()} clears the {@code started} flag.
     * The test creates a minimal concrete subclass of {@link RollingPolicyBase},
     * configures the required properties, starts the policy and then stops it.
     * The {@code isStarted()} method (inherited from {@link ch.qos.logback.core.spi.LifeCycle})
     * is used to assert the internal state before and after the call to {@code stop()}.
     */
    @Test
    public void testStop() {
        // ----- arrange -------------------------------------------------------
        // Create a minimal concrete RollingPolicyBase implementation.
        RollingPolicyBase concretePolicy = new RollingPolicyBase() {
            @Override
            public void rollover() {
                // No‑op for this test.
            }

            @Override
            public String getActiveFileName() {
                return null; // Not needed for this test.
            }
        };

        // Mock a FileAppender – the policy only needs a non‑null parent.
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);
        concretePolicy.setParent(mockAppender);

        // Provide a valid file name pattern so that start() succeeds.
        concretePolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // ----- act -----------------------------------------------------------
        // Start the policy – this should set the internal started flag to true.
        concretePolicy.start();

        // Verify that the policy reports being started.
        assertTrue("Policy should be started after start()", concretePolicy.isStarted());

        // Now stop the policy.
        concretePolicy.stop();

        // ----- assert --------------------------------------------------------
        // After stop() the started flag must be false.
        assertFalse("Policy should not be started after stop()", concretePolicy.isStarted());
    }
}
