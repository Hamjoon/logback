package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import java.io.OutputStream;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_stop_5_SBTest {

    // Minimal concrete subclass so we can instantiate the abstract OutputStreamAppender
    static class TestOutputStreamAppender extends OutputStreamAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testStop() throws Exception {
        // Arrange – create mocks for the output stream and encoder
        OutputStream mockStream = mock(OutputStream.class);
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = mock(Encoder.class);
        // Encoder must appear started to let the appender start successfully
        when(mockEncoder.isStarted()).thenReturn(true);

        // Create the appender and inject the mocks
        TestOutputStreamAppender appender = new TestOutputStreamAppender();
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockStream);

        // Act – start the appender (makes it “started”) and then stop it
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        appender.stop();

        // Assert – the underlying stream must be closed and the appender must be stopped
        verify(mockStream, times(1)).close();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }
}
