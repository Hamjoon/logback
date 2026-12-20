package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class RollingFileAppender_setRollingPolicy_9_SDTest {

    @Test
    public void testSetRollingPolicy() {
        // Prepare an appender with a context
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // 1) RollingPolicy that does NOT implement TriggeringPolicy
        RollingPolicy simplePolicy = mock(RollingPolicy.class);
        appender.setRollingPolicy(simplePolicy);
        assertSame("RollingPolicy should be set", simplePolicy, appender.getRollingPolicy());
        assertNull("TriggeringPolicy should remain null when policy does not implement it",
                appender.getTriggeringPolicy());
        // verify that the policy received the same context
        verify(simplePolicy).setContext(context);

        // 2) RollingPolicy that ALSO implements TriggeringPolicy
        Object combinedMock = mock(RollingPolicy.class,
                withSettings().extraInterfaces(TriggeringPolicy.class));
        RollingPolicy combinedPolicy = (RollingPolicy) combinedMock;
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> combinedTrigger = (TriggeringPolicy<Object>) combinedMock;

        // reset interactions on the mock before the second call
        reset(combinedPolicy);

        appender.setRollingPolicy(combinedPolicy);
        assertSame("Combined RollingPolicy should be set", combinedPolicy, appender.getRollingPolicy());
        assertSame("TriggeringPolicy should be the same instance as the RollingPolicy when it implements TriggeringPolicy",
                combinedTrigger, appender.getTriggeringPolicy());

        // verify that the combined policy also received the context
        verify(combinedPolicy).setContext(context);
    }
}
