package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;

import static org.junit.Assert.*;

public class OutputStreamAppender_writeOut_10_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code writeOut} method and
     * captures the byte array passed to {@code writeBytes}.
     */
    private static class TestableOutputStreamAppender
            extends OutputStreamAppender<DeferredProcessingAware> {

        private byte[] writtenBytes;

        // The signature must match the one defined in OutputStreamAppender.
        // In some Logback versions the method does not declare a checked exception,
        // so we omit the @Override annotation and the throws clause to stay compatible.
        protected void writeBytes(byte[] byteArray) {
            // Capture the bytes instead of writing to a real OutputStream.
            this.writtenBytes = byteArray;
        }

        /** Expose the protected method for testing. */
        public void callWriteOut(DeferredProcessingAware event) throws IOException {
            writeOut(event);
        }

        public byte[] getWrittenBytes() {
            return writtenBytes;
        }
    }

    @Test
    public void testWriteOut() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock an event (any object that implements DeferredProcessingAware)
        DeferredProcessingAware mockEvent = Mockito.mock(DeferredProcessingAware.class);

        // Mock an encoder that returns a known byte array when encode is called
        Encoder<DeferredProcessingAware> mockEncoder = Mockito.mock(Encoder.class);
        byte[] expectedBytes = new byte[] { 10, 20, 30 };
        Mockito.when(mockEncoder.encode(mockEvent)).thenReturn(expectedBytes);

        // Create the testable appender and inject the mock encoder
        TestableOutputStreamAppender appender = new TestableOutputStreamAppender();
        appender.setEncoder(mockEncoder);
        // The appender expects to be started before writing; start it to satisfy internal checks
        appender.start();

        // Act ----------------------------------------------------------------
        appender.callWriteOut(mockEvent);

        // Assert -------------------------------------------------------------
        // Verify that the encoder's encode method was invoked exactly once
        Mockito.verify(mockEncoder, Mockito.times(1)).encode(mockEvent);

        // Verify that the bytes captured by writeBytes match the encoder output
        assertArrayEquals(
                "The byte array written by writeOut should match the encoder output",
                expectedBytes,
                appender.getWrittenBytes()
        );
    }
}
