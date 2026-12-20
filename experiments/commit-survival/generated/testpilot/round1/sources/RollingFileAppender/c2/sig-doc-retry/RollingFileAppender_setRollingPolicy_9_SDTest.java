package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RollingPolicy;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class RollingFileAppender_setRollingPolicy_9_SDTest {

    @Test
    public void testSetRollingPolicy() {
        // create the appender and give it a context (required by the implementation)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());

        // mock a RollingPolicy that also implements TriggeringPolicy and ContextAware
        RollingPolicy policy = Mockito.mock(RollingPolicy.class,
                Mockito.withSettings()
                        .extraInterfaces(TriggeringPolicy.class, ContextAware.class));

        // invoke the method under test
        appender.setRollingPolicy(policy);

        // the rolling policy must be stored
        assertSame("Rolling policy should be stored in the appender", policy, appender.getRollingPolicy());

        // because the policy also implements TriggeringPolicy, it must become the triggering policy
        assertSame("Triggering policy should be set to the same instance when the policy implements TriggeringPolicy",
                policy, appender.getTriggeringPolicy());

        // the policy must receive the same context as the appender
        Mockito.verify((ContextAware) policy).setContext(appender.getContext());
    }
}
