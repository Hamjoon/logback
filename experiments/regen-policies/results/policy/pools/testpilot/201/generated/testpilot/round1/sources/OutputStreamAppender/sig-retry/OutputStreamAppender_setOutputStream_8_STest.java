package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class OutputStreamAppender_setOutputStream_8_STest {

    @Test
    public void testSetOutputStream() throws Exception {
        // Create the appender instance
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Mock an Encoder and attach it to the appender
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = Mockito.mock(Encoder.class);
        appender.setEncoder(encoder);

        // Prepare a dummy OutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Invoke the method under test
        appender.setOutputStream(baos);

        // Verify that the encoder was initialised with the provided stream
        // Encoder.init expects an OutputStream, so we verify with the same instance
        Mockito.verify(encoder, Mockito.times(1)).init(Mockito.same(baos));

        // Use reflection to inspect the private 'outputStream' field
        Field outputStreamField = OutputStreamAppender.class.getDeclaredField("outputStream");
        outputStreamField.setAccessible(true);
        OutputStream actualStream = (OutputStream) outputStreamField.get(appender);

        // Assert that the internal field now references the supplied stream
        assertSame("OutputStream field should be set to the provided stream", baos, actualStream);
    }
}
