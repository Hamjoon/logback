package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#isStarted()}.
 */
public class RollingPolicyBase_isStarted_5_STest {

    /**
     * A minimal concrete implementation of {@link RollingPolicyBase}
     * required for exercising the {@code start()} / {@code isStarted()} logic.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // No‑op for test purposes
        }
    }

    @Test
    public void testIsStarted() {
        // Create the policy instance.
        TestRollingPolicy policy = new TestRollingPolicy();

        // 1. Before any configuration it must report not started.
        assertFalse("Policy should not be started initially", policy.isStarted());

        // 2. Attempt to start without required configuration – it must stay not started.
        policy.start();
        assertFalse("Policy should remain not started when required fields are missing", policy.isStarted());

        // 3. Provide the mandatory configuration.
        FileAppender<?> mockAppender = Mockito.mock(FileAppender.class);
        policy.setParent(mockAppender);
        policy.setFileNamePattern(new FileNamePattern("test-%d{yyyy-MM-dd}.log", new ContextBase()));

        // 4. Start again – now it should be started.
        policy.start();
        assertTrue("Policy should be started after proper configuration", policy.isStarted());
    }
}
