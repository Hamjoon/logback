package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertArrayEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Test for {@link OutputStreamAppender#append(Object)}.
 */
public class OutputStreamAppender_append_4_STest {

    /**
     * A thin wrapper that exposes the protected {@code append} method for testing.
     */
    private static class TestableOutputStreamAppender extends OutputStreamAppender<DeferredProcessingAware> {
        void invokeAppend(DeferredProcessingAware event) {
            super.append(event);
        }
    }

    @Test
    public void testAppend() {
        // Arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = Mockito.mock(Encoder.class);
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);

        byte[] expectedBytes = "logback-test".getBytes(StandardCharsets.UTF_8);
        Mockito.when(encoder.encode(event)).thenReturn(expectedBytes);

        TestableOutputStreamAppender appender = new TestableOutputStreamAppender();
        appender.setOutputStream(baos);
        appender.setEncoder(encoder);
        appender.start(); // triggers encoder.start() internally

        // Act
        appender.invokeAppend(event);

        // Assert
        assertArrayEquals("The bytes written to the output stream must match the encoder output",
                expectedBytes, baos.toByteArray());

        // Verify that the encoder was actually used
        verify(encoder, times(1)).encode(event);
    }
}
