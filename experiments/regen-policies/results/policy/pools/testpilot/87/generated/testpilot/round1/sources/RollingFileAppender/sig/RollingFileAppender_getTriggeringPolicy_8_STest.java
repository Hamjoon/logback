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
import ch.qos.logback.core.rolling.TriggeringPolicy;

/**
 * Tests for {@link RollingFileAppender#getTriggeringPolicy()}.
 */
public class RollingFileAppender_getTriggeringPolicy_8_STest {

    @Test
    public void testGetTriggeringPolicy() {
        // Create a RollingFileAppender instance (type parameter can be any Object)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Initially the triggering policy should be null
        assertNull("TriggeringPolicy should be null before it is set", appender.getTriggeringPolicy());

        // Create a mock TriggeringPolicy
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockPolicy = (TriggeringPolicy<Object>) Mockito.mock(TriggeringPolicy.class);

        // Set the mock policy on the appender
        appender.setTriggeringPolicy(mockPolicy);

        // Verify that getTriggeringPolicy returns the same instance that was set
        assertSame("getTriggeringPolicy should return the policy that was set", mockPolicy, appender.getTriggeringPolicy());

        // Additionally, ensure that the policy is not null after setting
        assertNotNull("TriggeringPolicy should not be null after being set", appender.getTriggeringPolicy());
    }
}
