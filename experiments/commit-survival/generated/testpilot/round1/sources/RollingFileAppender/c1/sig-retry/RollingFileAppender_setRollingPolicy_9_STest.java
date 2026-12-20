package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link RollingFileAppender#setRollingPolicy(RollingPolicy)}.
 */
public class RollingFileAppender_setRollingPolicy_9_STest {

    @Test
    public void testSetRollingPolicy() {
        // Create an appender and give it a concrete context.
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());

        // Mock a RollingPolicy to verify interactions.
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);

        // Set the mocked policy on the appender.
        appender.setRollingPolicy(mockPolicy);

        // Verify that the policy received the appender as its parent.
        Mockito.verify(mockPolicy).setParent(appender);

        // The getter should return the exact instance we set.
        assertSame("Getter should return the policy that was set", mockPolicy, appender.getRollingPolicy());

        // Setting a null policy should clear the reference without throwing.
        appender.setRollingPolicy(null);
        assertNull("Getter should return null after setting a null policy", appender.getRollingPolicy());

        // No further interactions with the mock after the null assignment.
        Mockito.verifyNoMoreInteractions(mockPolicy);
    }
}
