package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingFileAppender#getTriggeringPolicy()}.
 */
public class RollingFileAppender_getTriggeringPolicy_8_STest {

    @Test
    public void testGetTriggeringPolicy() {
        // Create a RollingFileAppender instance (type parameter is irrelevant for this test)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Initially, no triggering policy should be set (null)
        assertNull("TriggeringPolicy should be null before being set", appender.getTriggeringPolicy());

        // Create a mock TriggeringPolicy
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockPolicy = Mockito.mock(TriggeringPolicy.class);

        // Set the mock policy on the appender
        appender.setTriggeringPolicy(mockPolicy);

        // Verify that getTriggeringPolicy returns the same instance that was set
        assertSame("getTriggeringPolicy should return the policy that was set", mockPolicy, appender.getTriggeringPolicy());
    }
}
