package ch.qos.logback.core.rolling;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingFileAppender_setTriggeringPolicy_10_STest {

    @Test
    public void testSetTriggeringPolicy() {
        // Create a RollingFileAppender instance (type parameter can be any Object)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();

        // Create a mock TriggeringPolicy
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockPolicy = (TriggeringPolicy<Object>) org.mockito.Mockito.mock(TriggeringPolicy.class);

        // Set the mock policy on the appender
        appender.setTriggeringPolicy(mockPolicy);

        // Verify that the getter returns the same instance that was set
        assertSame("The triggering policy returned by getTriggeringPolicy() should be the same instance that was set",
                mockPolicy, appender.getTriggeringPolicy());
    }
}
