package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OutputStreamAppender_writeOut_10_SBTest {

    /**
     * A concrete subclass that makes the protected {@code writeOut} method
     * publicly accessible for testing.
     */
    private static class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
        void callWriteOut(DeferredProcessingAware event) throws IOException {
            super.writeOut(event);
        }
    }

    @Test
    public void testWriteOut() throws Exception {
        // Arrange ------------------------------------------------------------
        // mock event
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);

        // mock encoder that returns a known byte array
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        byte[] expectedBytes = "logback-test".getBytes(StandardCharsets.UTF_8);
        Mockito.when(encoder.encode(event)).thenReturn(expectedBytes);

        // output stream that captures written bytes
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // appender under test
        TestAppender appender = new TestAppender();
        appender.setEncoder(encoder);
        appender.setOutputStream(baos);
        appender.start(); // validates configuration

        // Act ----------------------------------------------------------------
        appender.callWriteOut(event);

        // Assert -------------------------------------------------------------
        // verify that encoder.encode was invoked exactly once with the event
        Mockito.verify(encoder, Mockito.times(1)).encode(event);

        // the bytes written to the output stream must match the encoder output
        byte[] actual = baos.toByteArray();
        assertThat("output stream should contain the encoded bytes", actual, is(expectedBytes));
    }
}
