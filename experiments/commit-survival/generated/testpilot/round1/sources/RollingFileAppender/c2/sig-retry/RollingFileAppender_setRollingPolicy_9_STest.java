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
import static org.mockito.Mockito.*;

public class RollingFileAppender_setRollingPolicy_9_STest {

    @Test
    public void testSetRollingPolicy() {
        // Arrange: create a RollingFileAppender and a mock RollingPolicy
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);

        // Act: set the rolling policy on the appender
        appender.setRollingPolicy(mockPolicy);

        // Assert: the internal rollingPolicy field is the mock we supplied
        assertSame("RollingPolicy should be set on the appender", mockPolicy, appender.rollingPolicy);

        // Verify that the policy received the correct parent reference
        verify(mockPolicy, times(1)).setParent(appender);
        // Note: In the current Logback version the RollingPolicy interface does not
        // expose a setContext method directly, so we only verify setParent here.
    }
}
