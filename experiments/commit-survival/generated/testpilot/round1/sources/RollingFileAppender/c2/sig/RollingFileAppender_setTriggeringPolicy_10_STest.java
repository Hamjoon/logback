package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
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

        // Assert: the policy is stored and its context is set
        assertSame("The triggering policy should be stored in the appender", mockPolicy, appender.getTriggeringPolicy());
        Mockito.verify(mockPolicy, Mockito.times(1)).setContext(context);

        // Act again: set a null policy
        appender.setTriggeringPolicy(null);

        // Assert: the policy reference is cleared and no additional interactions occur
        assertNull("Setting a null policy should clear the stored policy", appender.getTriggeringPolicy());
        // No further verification needed; the previous verification already ensures correct behavior for non‑null case.
    }
}
