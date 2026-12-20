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
        // Create a RollingFileAppender instance and give it a real Context
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(ContextUtil.getContext());

        // Mock a RollingPolicy
        RollingPolicy mockPolicy = mock(RollingPolicy.class);

        // Invoke the method under test
        appender.setRollingPolicy(mockPolicy);

        // Verify that the RollingPolicy was stored inside the appender
        assertSame("The rolling policy should be the one that was set", mockPolicy, appender.getRollingPolicy());

        // Verify that the policy received the same context as the appender
        verify(mockPolicy, times(1)).setContext(appender.getContext());

        // Verify that the policy's parent was set to the appender itself
        verify(mockPolicy, times(1)).setParent(appender);
    }
}
