package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OutputStreamAppender_writeOut_10_STest {

    /**
     * A thin wrapper that makes the protected {@code writeOut} method visible for testing.
     */
    private static class TestableOutputStreamAppender<E extends DeferredProcessingAware>
            extends OutputStreamAppender<E> {

        void callWriteOut(E event) throws IOException {
            super.writeOut(event);
        }
    }

    @Test
    public void testWriteOut() throws IOException {
        // Arrange – a real output stream we can inspect
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Mock encoder – we make it write a known byte sequence to the output stream
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);
        final byte[] expectedBytes = "logback-test".getBytes();

        // When the encoder is asked to encode the event, write the expected bytes to the stream
        Mockito.doAnswer(invocation -> {
            // The appender sets the encoder's output stream before start(),
            // but because we are mocking we write directly to the baos.
            baos.write(expectedBytes);
            return null;
        }).when(encoder).doEncode(event);

        // Build the appender under test
        TestableOutputStreamAppender<DeferredProcessingAware> appender =
                new TestableOutputStreamAppender<>();

        appender.setOutputStream(baos);
        appender.setEncoder(encoder);
        appender.setImmediateFlush(true); // the default, but we set it explicitly
        appender.start(); // initialises the encoder with the output stream

        // Act – invoke the protected writeOut via the public wrapper
        appender.callWriteOut(event);

        // Assert – the encoder was invoked exactly once
        Mockito.verify(encoder, Mockito.times(1)).doEncode(event);

        // The bytes written by the encoder must be present in the underlying stream
        assertThat("Output stream should contain the encoded bytes",
                baos.toByteArray(), is(expectedBytes));

        // No error status should have been added
        assertThat("Appender should not have any error status",
                appender.getStatusManager().getCopyOfStatusList(),
                not(hasItem(Matchers.instanceOf(ErrorStatus.class))));
    }
}
