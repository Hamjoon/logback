package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingFileAppender#rollover()}.
 */
public class RollingFileAppender_rollover_5_STest {

    @Test
    public void testRollover() {
        // Arrange: create a RollingFileAppender and inject a mocked RollingPolicy
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());

        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);
        // The mock does not need to do anything on rollover; just verify the call.
        Mockito.doNothing().when(mockPolicy).rollover();

        appender.setRollingPolicy(mockPolicy);
        // Starting the appender is required before invoking rollover()
        appender.start();

        // Act: invoke the method under test
        appender.rollover();

        // Assert: the RollingPolicy's rollover method should have been called exactly once
        Mockito.verify(mockPolicy, Mockito.times(1)).rollover();

        // Additionally, ensure the appender is still started (no side‑effects)
        assertTrue(appender.isStarted());
    }
}
