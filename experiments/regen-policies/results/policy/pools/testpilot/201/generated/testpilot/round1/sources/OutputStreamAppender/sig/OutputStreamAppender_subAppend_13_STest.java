package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertArrayEquals;

/**
 * Tests for {@link OutputStreamAppender#subAppend(Object)}.
 */
public class OutputStreamAppender_subAppend_13_STest {

    @Test
    public void testSubAppend() {
        // ----- arrange -------------------------------------------------------
        // a byte array that the mock encoder will return
        final byte[] encodedBytes = "log message".getBytes(StandardCharsets.UTF_8);

        // mock encoder that returns the above byte array for any event
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = Mockito.mock(Encoder.class);
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);
        Mockito.when(encoder.encode(event)).thenReturn(encodedBytes);

        // output stream that will receive the bytes written by the appender
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // create and configure the appender
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();
        appender.setOutputStream(baos);
        appender.setEncoder(encoder);
        appender.setImmediateFlush(true); // ensure flush is attempted
        appender.start(); // initialise internal state (calls encoder.start() etc.)

        // ----- act -----------------------------------------------------------
        // subAppend is protected, but we are in the same package, so we can call it directly
        appender.subAppend(event);

        // ----- assert --------------------------------------------------------
        // the bytes written to the output stream must be exactly what the encoder returned
        assertArrayEquals("The output stream should contain the encoded bytes", encodedBytes, baos.toByteArray());

        // verify that the encoder was actually invoked
        Mockito.verify(encoder).encode(event);
    }
}
