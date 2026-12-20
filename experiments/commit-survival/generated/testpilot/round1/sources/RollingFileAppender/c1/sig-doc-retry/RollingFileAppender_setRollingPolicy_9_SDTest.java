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
        // ------------------------------------------------------------
        // Arrange – create a RollingFileAppender and give it a context
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(context);

        // ------------------------------------------------------------
        // Act & Assert – policy that does NOT implement TriggeringPolicy
        // ------------------------------------------------------------
        RollingPolicy simplePolicy = Mockito.mock(RollingPolicy.class);
        appender.setRollingPolicy(simplePolicy);

        // the rolling policy should be stored
        assertSame("RollingPolicy should be set", simplePolicy, appender.getRollingPolicy());
        // no triggering policy should be set because the policy does not implement it
        assertNull("TriggeringPolicy should remain null when policy does not implement it",
                appender.getTriggeringPolicy());
        // the policy must receive the same context as the appender
        Mockito.verify((ContextAware) simplePolicy).setContext(context);

        // reset mock interactions for a clean verification later
        Mockito.reset(simplePolicy);

        // ------------------------------------------------------------
        // Act & Assert – policy that also implements TriggeringPolicy
        // ------------------------------------------------------------
        // Create a mock that implements both RollingPolicy and TriggeringPolicy
        RollingPolicy combinedPolicy = Mockito.mock(
                RollingPolicy.class,
                Mockito.withSettings().extraInterfaces(TriggeringPolicy.class));

        appender.setRollingPolicy(combinedPolicy);

        // the rolling policy should be updated
        assertSame("RollingPolicy should be updated to the combined policy",
                combinedPolicy, appender.getRollingPolicy());
        // because the policy also implements TriggeringPolicy, the appender should
        // automatically use it as its triggering policy
        assertSame("TriggeringPolicy should be set to the combined policy",
                combinedPolicy, appender.getTriggeringPolicy());
        // the combined policy must also receive the appender's context
        Mockito.verify((ContextAware) combinedPolicy).setContext(context);
    }
}
