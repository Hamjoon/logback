package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link RollingFileAppender#getRollingPolicy()}.
 */
public class RollingFileAppender_getRollingPolicy_7_STest {

    @Test
    public void testGetRollingPolicy() {
        // Create a RollingFileAppender instance (type parameter is irrelevant for this test)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Provide a context – required for many Logback components
        appender.setContext(new ContextBase());

        // Initially, no RollingPolicy should be set
        assertNull("RollingPolicy should be null before being set", appender.getRollingPolicy());

        // Create a mock RollingPolicy
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);

        // Assign the mock policy to the appender
        appender.setRollingPolicy(mockPolicy);

        // Verify that getRollingPolicy returns the same instance that was set
        assertSame("getRollingPolicy should return the policy that was set", mockPolicy, appender.getRollingPolicy());

        // Ensure that the policy is not inadvertently changed after a start/stop cycle
        appender.start();   // start the appender (will also start the policy if configured correctly)
        assertSame("RollingPolicy should remain unchanged after start()", mockPolicy, appender.getRollingPolicy());

        appender.stop();
        assertSame("RollingPolicy should remain unchanged after stop()", mockPolicy, appender.getRollingPolicy());
    }
}
