package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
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
        // Arrange: create a RollingFileAppender and a mock TriggeringPolicy
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase()); // context is required for proper initialization
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockPolicy = (TriggeringPolicy<Object>) Mockito.mock(TriggeringPolicy.class);

        // Act: set the mock policy and retrieve it via the getter
        appender.setTriggeringPolicy(mockPolicy);
        TriggeringPolicy<Object> retrievedPolicy = appender.getTriggeringPolicy();

        // Assert: the retrieved policy should be the same instance that was set
        assertSame("The retrieved triggering policy should be the one that was set", mockPolicy, retrievedPolicy);
    }
}
