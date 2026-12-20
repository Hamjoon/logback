package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link RollingFileAppender#stop()} method.
 */
public class RollingFileAppender_stop_2_STest {

    @Test
    public void testStop() {
        // Arrange – create a RollingFileAppender with a mocked RollingPolicy
        ContextBase context = new ContextBase();
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setFile("target/rollingFileAppender_stop_test.log");

        // Mock Encoder – required for the appender to start successfully
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = Mockito.mock(Encoder.class);
        // make the encoder appear started after the appender calls encoder.start()
        Mockito.when(mockEncoder.isStarted()).thenReturn(true);
        appender.setEncoder(mockEncoder);

        // Mock RollingPolicy (it implements LifeCycle, therefore has a stop() method)
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);
        appender.setRollingPolicy(mockPolicy);

        // (Optional) mock a TriggeringPolicy – not required for this test
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockTrigger = Mockito.mock(TriggeringPolicy.class);
        appender.setTriggeringPolicy(mockTrigger);

        // Act – start the appender (so that isStarted() is true) and then stop it
        appender.start();
        assertTrue("Appender should be started before stop()", appender.isStarted());

        appender.stop();

        // Assert – the appender is no longer started and the RollingPolicy's stop() was invoked
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
        Mockito.verify(mockPolicy, Mockito.times(1)).stop();
    }
}
