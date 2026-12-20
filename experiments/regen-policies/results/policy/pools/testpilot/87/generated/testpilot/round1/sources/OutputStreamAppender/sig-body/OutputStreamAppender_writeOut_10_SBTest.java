package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.mockito.Mockito;

/**
 * Tests the protected {@code writeOut(E)} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_writeOut_10_SBTest {

    /**
     * Simple event implementation required by the generic type of the appender.
     */
    private static class SimpleEvent implements DeferredProcessingAware {
        @Override
        public void prepareForDeferredProcessing() {
            // no‑op for this test
        }
    }

    /**
     * Subclass that exposes the protected {@code writeOut} method as public for testing.
     */
    private static class TestableOutputStreamAppender extends OutputStreamAppender<DeferredProcessingAware> {
        public void publicWriteOut(DeferredProcessingAware e) throws IOException {
            super.writeOut(e);
        }
    }

    @Test
    public void testWriteOut() throws Exception {
        // Arrange: create a mock encoder that returns a known byte array
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        byte[] expectedBytes = "logback-test".getBytes("UTF-8");
        Mockito.when(mockEncoder.encode(Mockito.any(DeferredProcessingAware.class))).thenReturn(expectedBytes);

        // Prepare the appender with the mock encoder and a ByteArrayOutputStream
        TestableOutputStreamAppender appender = new TestableOutputStreamAppender();
        appender.setEncoder(mockEncoder);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        // The appender expects to be started before writing; start it to initialise internal state
        appender.start();

        // Act: invoke the protected writeOut via the public wrapper
        SimpleEvent event = new SimpleEvent();
        appender.publicWriteOut(event);

        // Assert: the bytes written to the output stream match the encoder output
        byte[] actual = baos.toByteArray();
        assertArrayEquals("The bytes written by writeOut should match the encoder output", expectedBytes, actual);
    }
}
