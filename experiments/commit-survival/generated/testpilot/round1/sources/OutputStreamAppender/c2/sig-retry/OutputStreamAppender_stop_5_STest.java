package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.OutputStream;

/**
 * Tests the {@link OutputStreamAppender#stop()} method.
 */
public class OutputStreamAppender_stop_5_STest {

    @Test
    public void testStop() {
        // Arrange: create the appender and inject mocked collaborators
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = Mockito.mock(Encoder.class);
        OutputStream os = Mockito.mock(OutputStream.class);

        appender.setEncoder(encoder);
        appender.setOutputStream(os);

        // Act: start the appender (so that stop() has work to do) and then stop it
        appender.start();
        assertTrue("Appender should be started before stop()", appender.isStarted());

        appender.stop();

        // Assert: encoder should be stopped (not closed)
        Mockito.verify(encoder).stop();

        // Assert: output stream should be flushed and closed
        Mockito.verify(os).flush();
        Mockito.verify(os).close();

        // Assert: appender is no longer started
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }
}
