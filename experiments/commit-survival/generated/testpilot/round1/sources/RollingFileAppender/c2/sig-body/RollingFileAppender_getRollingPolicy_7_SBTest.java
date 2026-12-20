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
public class RollingFileAppender_getRollingPolicy_7_SBTest {

    @Test
    public void testGetRollingPolicy() {
        // Create a RollingFileAppender instance (type parameter is irrelevant for this test)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Initially, no rolling policy should be set
        assertNull("RollingPolicy should be null before it is set", appender.getRollingPolicy());

        // Create a mock RollingPolicy
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);

        // Assign the mock policy to the appender
        appender.setRollingPolicy(mockPolicy);

        // Verify that getRollingPolicy returns the same instance that was set
        assertSame("getRollingPolicy should return the policy that was set", mockPolicy, appender.getRollingPolicy());

        // Additionally, ensure that the returned object is indeed an instance of RollingPolicy
        assertThat(appender.getRollingPolicy(), Matchers.instanceOf(RollingPolicy.class));
    }
}
