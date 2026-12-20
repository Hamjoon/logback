package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import java.io.OutputStream;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link OutputStreamAppender#stop()}.
 */
public class OutputStreamAppender_stop_5_STest {

    @Test
    public void testStop() {
        // Arrange: create mocks for the output stream and the encoder
        OutputStream mockOs = Mockito.mock(OutputStream.class);
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = Mockito.mock(Encoder.class);

        // Create the appender and inject the mocks using the public API
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockOs);

        // Start the appender so that it is in the "started" state
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Act: stop the appender
        appender.stop();

        // Assert: the output stream must be closed and the encoder stopped
        Mockito.verify(mockOs).close();
        Mockito.verify(mockEncoder).stop();

        // The appender must no longer be in the started state
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
