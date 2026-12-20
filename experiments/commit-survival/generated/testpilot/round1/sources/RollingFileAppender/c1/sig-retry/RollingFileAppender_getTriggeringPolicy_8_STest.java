package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class RollingFileAppender_getTriggeringPolicy_8_STest {

    @Test
    public void testGetTriggeringPolicy() {
        // Create a RollingFileAppender instance and give it a context (required for internal checks)
        RollingFileAppender<String> appender = new RollingFileAppender<>();

        // Use a concrete Context implementation instead of the static ContextUtil call
        Context context = new ContextBase();
        appender.setContext(context);

        // Before any policy is set, the getter should return null
        assertNull("TriggeringPolicy should be null before it is set", appender.getTriggeringPolicy());

        // Create a mock TriggeringPolicy and assign it to the appender
        @SuppressWarnings("unchecked")
        TriggeringPolicy<String> mockPolicy = (TriggeringPolicy<String>) Mockito.mock(TriggeringPolicy.class);
        appender.setTriggeringPolicy(mockPolicy);

        // The getter must now return the exact instance that was set
        assertSame("getTriggeringPolicy should return the policy that was set", mockPolicy, appender.getTriggeringPolicy());
    }
}
