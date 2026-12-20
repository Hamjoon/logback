package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingFileAppender#getTriggeringPolicy()}.
 */
public class RollingFileAppender_getTriggeringPolicy_8_SBTest {

    @Test
    public void testGetTriggeringPolicy() {
        // Create a RollingFileAppender instance (type parameter can be any Object)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Mock a TriggeringPolicy
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockPolicy = Mockito.mock(TriggeringPolicy.class);

        // Inject the mock policy into the appender
        appender.setTriggeringPolicy(mockPolicy);

        // Verify that getTriggeringPolicy returns the same instance that was set
        assertSame("The returned TriggeringPolicy should be the one that was set",
                mockPolicy, appender.getTriggeringPolicy());
    }
}
