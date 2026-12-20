package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link RollingFileAppender#setTriggeringPolicy(TriggeringPolicy)}.
 */
public class RollingFileAppender_setTriggeringPolicy_10_STest {

    @Test
    public void testSetTriggeringPolicy() {
        // Arrange: create a RollingFileAppender and a mock TriggeringPolicy
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        Context context = new ContextBase();
        appender.setContext(context);

        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockPolicy = (TriggeringPolicy<Object>) Mockito.mock(TriggeringPolicy.class);

        // Act: set the triggering policy on the appender
        appender.setTriggeringPolicy(mockPolicy);

        // Assert: the appender should return the same policy instance
        assertSame("The triggering policy should be stored in the appender", mockPolicy, appender.getTriggeringPolicy());

        // Verify that the policy received the appender's context
        Mockito.verify((ContextAware) mockPolicy, Mockito.times(1)).setContext(context);
    }
}
