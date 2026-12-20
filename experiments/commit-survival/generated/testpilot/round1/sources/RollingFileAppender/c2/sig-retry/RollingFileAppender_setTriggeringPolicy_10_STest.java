package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingFileAppender#setTriggeringPolicy(TriggeringPolicy)}.
 */
public class RollingFileAppender_setTriggeringPolicy_10_STest {

    @Test
    public void testSetTriggeringPolicy() {
        // Arrange: create a RollingFileAppender and a mock TriggeringPolicy
        ContextBase context = new ContextBase();
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(context);

        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockPolicy = (TriggeringPolicy<Object>) Mockito.mock(TriggeringPolicy.class);

        // Act: set the mock policy
        appender.setTriggeringPolicy(mockPolicy);

        // Assert: the policy is stored
        assertSame("The triggering policy should be stored in the appender", mockPolicy, appender.getTriggeringPolicy());

        // Act again: set a null policy
        appender.setTriggeringPolicy(null);

        // Assert: the policy reference is cleared
        assertNull("Setting a null policy should clear the stored policy", appender.getTriggeringPolicy());
    }
}
