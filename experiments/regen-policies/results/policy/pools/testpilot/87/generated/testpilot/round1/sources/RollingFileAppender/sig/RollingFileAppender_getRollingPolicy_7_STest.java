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
 * Tests for {@link RollingFileAppender#getRollingPolicy()}.
 */
public class RollingFileAppender_getRollingPolicy_7_STest {

    @Test
    public void testGetRollingPolicy() {
        // Create a RollingFileAppender instance (generic type is irrelevant for this test)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Initially the rolling policy should be null
        assertNull("RollingPolicy should be null before it is set", appender.getRollingPolicy());

        // Create a mock RollingPolicy
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);

        // Set the mock policy on the appender
        appender.setRollingPolicy(mockPolicy);

        // Verify that getRollingPolicy returns the same instance that was set
        assertSame("getRollingPolicy should return the policy that was set", mockPolicy, appender.getRollingPolicy());

        // Additionally, ensure that the policy is not a different object
        assertNotEquals("Returned policy should not be a different object", new Object(), appender.getRollingPolicy());
    }
}
