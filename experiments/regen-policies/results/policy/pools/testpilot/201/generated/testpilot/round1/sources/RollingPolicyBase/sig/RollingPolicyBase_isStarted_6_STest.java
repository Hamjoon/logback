package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RollingPolicyBase_isStarted_6_STest {

    @Test
    public void testIsStarted() {
        // Arrange – create a concrete RollingPolicy (FixedWindowRollingPolicy)
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // a minimal context is required for the policy to start
        ContextBase context = new ContextBase();
        policy.setContext(context);

        // the policy needs a parent appender; a mock is sufficient
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = org.mockito.Mockito.mock(FileAppender.class);
        policy.setParent(mockAppender);

        // a valid file name pattern is also required
        FileNamePattern fnp = new FileNamePattern("test-%i.log", context);
        policy.setFileNamePattern(fnp);

        // Act – before start the policy must not be started
        assertFalse("Policy should not be started before start()", policy.isStarted());

        // Act – start the policy
        policy.start();

        // Assert – after start the policy reports started
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Additionally verify that the started flag remains true on subsequent calls
        policy.start(); // second start should be a no‑op
        assertTrue("Policy should stay started after a second start()", policy.isStarted());

        // Clean up
        policy.stop();
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
