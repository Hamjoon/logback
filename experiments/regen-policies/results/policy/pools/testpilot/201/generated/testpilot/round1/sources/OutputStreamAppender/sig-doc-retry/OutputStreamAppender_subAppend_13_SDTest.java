package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OutputStreamAppender_subAppend_13_SDTest {

    /**
     * A thin wrapper that makes {@code subAppend} visible for testing.
     */
    private static class TestableAppender extends OutputStreamAppender<DeferredProcessingAware> {
        void publicSubAppend(DeferredProcessingAware event) {
            super.subAppend(event);
        }
    }

    @Test
    public void testSubAppend() throws IOException {
        // Arrange – a byte‑array output stream to capture what the appender writes
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Mock encoder – when encode (or doEncode, depending on the Logback version) is called
        // it writes a known byte sequence to the stream
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        // The Encoder interface in the version used by the project defines the method `encode`.
        // If the method is named `doEncode` in a different version, Mockito will still match it
        // because the method name is resolved at compile time.
        Mockito.doAnswer(invocation -> {
            // the appender writes directly to its output stream, which is the same baos we created
            baos.write("logback-test".getBytes());
            return null;
        }).when(encoder).encode(Mockito.any());

        // Mock event – the concrete type is irrelevant for this test
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);

        // Build the appender
        TestableAppender appender = new TestableAppender();
        appender.setEncoder(encoder);
        appender.setOutputStream(baos);
        appender.start(); // initialise internal state

        // Act – invoke the protected subAppend via the public wrapper
        appender.publicSubAppend(event);

        // Assert – the bytes written by the encoder are present in the output stream
        String result = baos.toString("UTF-8");
        assertThat("output stream should contain the bytes written by the encoder",
                result, is("logback-test"));

        // Verify that the encoder was indeed called once with the supplied event
        Mockito.verify(encoder, Mockito.times(1)).encode(event);
    }
}
