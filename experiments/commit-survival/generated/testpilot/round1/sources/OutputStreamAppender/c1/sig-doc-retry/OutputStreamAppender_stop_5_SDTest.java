package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code stop()} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_stop_5_SDTest {

    @Test
    public void testStop() throws Exception {
        // Arrange: create the appender and inject mocks
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        java.io.OutputStream mockOs = Mockito.mock(java.io.OutputStream.class);
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = Mockito.mock(Encoder.class);

        // Use the public API to inject the mocks
        appender.setOutputStream(mockOs);
        appender.setEncoder(mockEncoder);

        // Starting the appender puts it into the "started" state.
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Act: stop the appender
        appender.stop();

        // Assert: the underlying stream is closed, the encoder is stopped,
        // and the appender is no longer started.
        Mockito.verify(mockOs).close();
        Mockito.verify(mockEncoder).stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
