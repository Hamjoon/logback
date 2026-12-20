package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.spi.TriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingFileAppender#setTriggeringPolicy(TriggeringPolicy)}.
 */
public class RollingFileAppender_setTriggeringPolicy_10_STest {

    @Test
    public void testSetTriggeringPolicy() {
        // Arrange: create a RollingFileAppender and a mock TriggeringPolicy
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        ContextBase context = new ContextBase();
        appender.setContext(context);

        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockPolicy = (TriggeringPolicy<Object>) Mockito.mock(TriggeringPolicy.class);

        // Act: set the triggering policy on the appender
        appender.setTriggeringPolicy(mockPolicy);

        // Assert: the appender should return the same policy via its getter
        assertSame("The triggering policy should be stored in the appender", mockPolicy, appender.getTriggeringPolicy());

        // Verify that the policy received the same context as the appender
        Mockito.verify(mockPolicy, Mockito.times(1)).setContext(context);
    }
}
