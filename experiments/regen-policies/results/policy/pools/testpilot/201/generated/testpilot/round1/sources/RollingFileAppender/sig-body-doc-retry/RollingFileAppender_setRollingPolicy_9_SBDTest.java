package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RollingFileAppender_setRollingPolicy_9_SBDTest {

    @Test
    public void testSetRollingPolicy() {
        // Create the appender and give it a context (required for internal checks)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        Context context = new ContextUtil().getContext();   // obtain a Context instance
        appender.setContext(context);

        // Create a mock RollingPolicy that also implements TriggeringPolicy
        RollingPolicy rollingPolicyMock = mock(RollingPolicy.class,
                withSettings().extraInterfaces(TriggeringPolicy.class));

        // Set the rolling policy
        appender.setRollingPolicy(rollingPolicyMock);

        // Verify that the rolling policy was stored correctly
        assertSame("Rolling policy should be the one we set",
                rollingPolicyMock, appender.getRollingPolicy());

        // Because the mock also implements TriggeringPolicy, the appender should have
        // set its triggeringPolicy to the same instance
        TriggeringPolicy<Object> tp = appender.getTriggeringPolicy();
        assertNotNull("Triggering policy should be set when rolling policy implements TriggeringPolicy", tp);
        assertSame("Triggering policy should be the same instance as the rolling policy",
                rollingPolicyMock, tp);
    }
}
