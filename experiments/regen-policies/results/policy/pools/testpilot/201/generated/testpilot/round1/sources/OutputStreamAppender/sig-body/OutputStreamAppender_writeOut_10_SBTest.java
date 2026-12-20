package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_writeOut_10_SBTest {

    /**
     * Subclass that makes the protected {@code writeOut} method visible for testing.
     */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {
        void publicWriteOut(E event) throws IOException {
            super.writeOut(event);
        }
    }

    @Test
    public void testWriteOut() throws Exception {
        // Arrange: create a testable appender, a mock encoder and a dummy event.
        TestableOutputStreamAppender<DeferredProcessingAware> appender = new TestableOutputStreamAppender<>();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = mock(Encoder.class);
        byte[] expectedBytes = "logback-test".getBytes("UTF-8");
        when(encoder.encode(any(DeferredProcessingAware.class))).thenReturn(expectedBytes);
        appender.setEncoder(encoder);

        // The appender must be started so that internal checks (e.g., encoder not null) pass.
        appender.start();

        DeferredProcessingAware event = mock(DeferredProcessingAware.class);

        // Act: invoke the protected writeOut via the public wrapper.
        appender.publicWriteOut(event);

        // Assert: the bytes produced by the encoder are written to the output stream.
        assertArrayEquals("The output stream should contain the encoded bytes",
                expectedBytes, baos.toByteArray());

        // Verify that the encoder was indeed called with the supplied event.
        verify(encoder, times(1)).encode(event);
    }
}
