package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link RollingFileAppender#getRollingPolicy()}.
 */
public class RollingFileAppender_getRollingPolicy_7_SBTest {

    @Test
    public void testGetRollingPolicy() {
        // Create a new RollingFileAppender instance (type parameter is Object for simplicity)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Initially, no rolling policy should be set
        assertNull("RollingPolicy should be null before being set", appender.getRollingPolicy());

        // Create a mock RollingPolicy
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);

        // Set the mock policy on the appender
        appender.setRollingPolicy(mockPolicy);

        // Verify that getRollingPolicy returns the same instance that was set
        RollingPolicy returnedPolicy = appender.getRollingPolicy();
        assertNotNull("RollingPolicy should not be null after being set", returnedPolicy);
        assertSame("Returned RollingPolicy should be the same instance that was set", mockPolicy, returnedPolicy);

        // Additional sanity check using Hamcrest matcher
        assertThat(returnedPolicy, is(sameInstance(mockPolicy)));
    }
}
