package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class OutputStreamAppender_setOutputStream_8_SDTest {

    @Test
    public void testSetOutputStream() throws Exception {
        // Create the appender instance
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Mock an encoder and attach it to the appender
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        appender.setEncoder(encoder);

        // Prepare a concrete OutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Invoke the method under test
        appender.setOutputStream(baos);

        // Verify that the encoder was initialized with the same stream
        Mockito.verify(encoder).init(Mockito.eq((OutputStream) baos));

        // Use reflection to obtain the (protected) outputStream field from the appender
        Field outputStreamField = OutputStreamAppender.class.getDeclaredField("outputStream");
        outputStreamField.setAccessible(true);
        Object fieldValue = outputStreamField.get(appender);

        // Assert that the field now references the stream we supplied
        assertSame("Appender's outputStream field should be the stream passed to setOutputStream",
                baos, fieldValue);
    }
}
