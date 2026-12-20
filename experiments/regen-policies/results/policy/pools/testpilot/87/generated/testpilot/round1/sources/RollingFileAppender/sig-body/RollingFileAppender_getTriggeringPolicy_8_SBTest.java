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
 * Tests for {@link RollingFileAppender#getTriggeringPolicy()}.
 */
public class RollingFileAppender_getTriggeringPolicy_8_SBTest {

    @Test
    public void testGetTriggeringPolicy() {
        // Create a RollingFileAppender instance (raw type is acceptable for the test)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Initially the triggering policy should be null
        assertNull("TriggeringPolicy should be null before it is set", appender.getTriggeringPolicy());

        // Create a mock TriggeringPolicy
        TriggeringPolicy<Object> mockPolicy = Mockito.mock(TriggeringPolicy.class);

        // Set the mock policy on the appender
        appender.setTriggeringPolicy(mockPolicy);

        // Verify that getTriggeringPolicy returns the same instance that was set
        assertSame("getTriggeringPolicy should return the policy that was set", mockPolicy, appender.getTriggeringPolicy());
    }
}
