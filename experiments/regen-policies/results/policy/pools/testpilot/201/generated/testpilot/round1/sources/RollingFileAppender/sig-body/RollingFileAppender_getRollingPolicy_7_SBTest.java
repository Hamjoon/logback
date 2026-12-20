package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingFileAppender#getRollingPolicy()}.
 */
public class RollingFileAppender_getRollingPolicy_7_SBTest {

    @Test
    public void testGetRollingPolicy() {
        // Create a RollingFileAppender instance (type parameter is irrelevant for this test)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // By default the rolling policy should be null
        assertNull("RollingPolicy should be null before it is set", appender.getRollingPolicy());

        // Create a mock RollingPolicy and assign it to the appender
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);
        appender.setRollingPolicy(mockPolicy);

        // The getter must now return the exact instance that was set
        assertSame("RollingPolicy getter should return the policy that was set", mockPolicy, appender.getRollingPolicy());
    }
}
