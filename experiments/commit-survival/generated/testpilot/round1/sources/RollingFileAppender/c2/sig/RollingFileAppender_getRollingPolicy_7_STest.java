package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link RollingFileAppender#getRollingPolicy()}.
 */
public class RollingFileAppender_getRollingPolicy_7_STest {

    @Test
    public void testGetRollingPolicy() {
        // Create a RollingFileAppender instance (type parameter is irrelevant for this test)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Provide a context – required for many Logback components, though not strictly for getRollingPolicy()
        appender.setContext(ContextUtil.getContext());

        // Initially, no RollingPolicy should be set
        assertNull("RollingPolicy should be null before being set", appender.getRollingPolicy());

        // Create a mock RollingPolicy
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);

        // Assign the mock policy to the appender
        appender.setRollingPolicy(mockPolicy);

        // Verify that getRollingPolicy returns the same instance that was set
        assertSame("getRollingPolicy should return the policy that was set", mockPolicy, appender.getRollingPolicy());

        // Additionally, ensure that the policy is not inadvertently changed after a start/stop cycle
        appender.start();   // start the appender (will also start the policy if configured correctly)
        assertSame("RollingPolicy should remain unchanged after start()", mockPolicy, appender.getRollingPolicy());
        appender.stop();
        assertSame("RollingPolicy should remain unchanged after stop()", mockPolicy, appender.getRollingPolicy());
    }
}
