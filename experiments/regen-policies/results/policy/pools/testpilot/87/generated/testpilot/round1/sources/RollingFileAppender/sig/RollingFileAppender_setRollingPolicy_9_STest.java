package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RollingPolicy;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingFileAppender#setRollingPolicy(RollingPolicy)}.
 */
public class RollingFileAppender_setRollingPolicy_9_STest {

    @Test
    public void testSetRollingPolicy() {
        // Create the appender and give it a concrete context.
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // Mock a RollingPolicy.
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);

        // Set the mocked policy on the appender.
        appender.setRollingPolicy(mockPolicy);

        // Verify that the appender now returns the same policy instance.
        assertSame("The rolling policy should be the one that was set", mockPolicy, appender.getRollingPolicy());

        // Verify that the appender passed its context to the policy.
        Mockito.verify(mockPolicy, Mockito.times(1)).setContext(context);

        // Setting a null policy should clear the reference.
        appender.setRollingPolicy(null);
        assertNull("The rolling policy should be cleared when null is set", appender.getRollingPolicy());
    }
}
