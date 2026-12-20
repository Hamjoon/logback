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

    /**
     * A thin subclass that exposes the protected {@code outputStream} field
     * so that we can inject a mock.
     */
    private static class TestableOutputStreamAppender extends OutputStreamAppender<Object> {
        void setOutputStream(OutputStream os) {
            this.outputStream = os;
        }
    }

    @Test
    public void testStop() {
        // Arrange: create mocks for the output stream and the encoder
        OutputStream mockOs = Mockito.mock(OutputStream.class);
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = Mockito.mock(Encoder.class);

        // Create the appender and inject the mocks
        TestableOutputStreamAppender appender = new TestableOutputStreamAppender();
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
