package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OutputStreamAppender_setOutputStream_8_SBDTest {

    @Test
    public void testSetOutputStream() throws Exception {
        // Mock two distinct OutputStreams
        OutputStream firstStream = Mockito.mock(OutputStream.class);
        OutputStream secondStream = Mockito.mock(OutputStream.class);

        // Create a minimal concrete subclass of OutputStreamAppender
        OutputStreamAppender<Object> appender = new OutputStreamAppender<Object>() {
            // No additional behaviour needed for this test
        };

        // First assignment – should simply store the stream
        appender.setOutputStream(firstStream);
        Field outputStreamField = OutputStreamAppender.class.getDeclaredField("outputStream");
        outputStreamField.setAccessible(true);
        assertSame("First stream should be stored", firstStream, outputStreamField.get(appender));

        // Second assignment – should close the previous stream and replace it
        appender.setOutputStream(secondStream);

        // Verify that the first stream was closed exactly once
        Mockito.verify(firstStream, Mockito.times(1)).close();

        // Verify that the second stream has NOT been closed yet
        Mockito.verify(secondStream, Mockito.never()).close();

        // Verify that the internal reference now points to the second stream
        assertSame("Second stream should replace the first", secondStream, outputStreamField.get(appender));
    }
}
