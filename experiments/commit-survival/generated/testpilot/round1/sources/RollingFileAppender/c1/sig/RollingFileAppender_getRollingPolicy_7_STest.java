package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingFileAppender#getRollingPolicy()}.
 */
public class RollingFileAppender_getRollingPolicy_7_STest {

    @Test
    public void testGetRollingPolicy() {
        // Create a RollingFileAppender instance (raw type is sufficient for the test)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // By default the rolling policy should be null
        assertNull("RollingPolicy should be null before it is set", appender.getRollingPolicy());

        // Create a mock RollingPolicy
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);

        // Set the mock policy on the appender
        appender.setRollingPolicy(mockPolicy);

        // Verify that getRollingPolicy returns the same instance that was set
        assertSame("getRollingPolicy should return the policy that was set", mockPolicy, appender.getRollingPolicy());
    }
}
