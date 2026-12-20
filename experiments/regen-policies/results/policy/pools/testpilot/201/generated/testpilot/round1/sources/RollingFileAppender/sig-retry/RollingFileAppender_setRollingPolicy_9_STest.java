package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RollingFileAppender_setRollingPolicy_9_STest {

    @Test
    public void testSetRollingPolicy() {
        // Create a RollingFileAppender instance and give it a real Context
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());

        // Mock a RollingPolicy
        RollingPolicy mockPolicy = mock(RollingPolicy.class);

        // Invoke the method under test
        appender.setRollingPolicy(mockPolicy);

        // Verify that the RollingPolicy was stored inside the appender
        assertSame("The rolling policy should be the one that was set", mockPolicy, appender.getRollingPolicy());

        // Verify that the policy's parent was set to the appender itself
        verify(mockPolicy, times(1)).setParent(appender);
    }
}
