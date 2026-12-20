package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link OutputStreamAppender#closeOutputStream()}.
 */
public class OutputStreamAppender_closeOutputStream_6_SBDTest {

    /**
     * A concrete subclass that exposes the protected {@code closeOutputStream()} method.
     */
    private static class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
        void invokeCloseOutputStream() {
            closeOutputStream();
        }
    }

    @Test
    public void testCloseOutputStream() throws IOException {
        // Arrange
        Encoder<DeferredProcessingAware> mockEncoder = Mockito.mock(Encoder.class);
        OutputStream mockOutputStream = Mockito.mock(OutputStream.class);

        TestAppender appender = new TestAppender();
        appender.setEncoder(mockEncoder);
        // Directly set the protected field (allowed because we are in a subclass)
        appender.outputStream = mockOutputStream;

        // Act
        appender.invokeCloseOutputStream();

        // Assert
        // Verify that encoder.close() is called before outputStream.close()
        InOrder inOrder = Mockito.inOrder(mockEncoder, mockOutputStream);
        inOrder.verify(mockEncoder).close();
        inOrder.verify(mockOutputStream).close();

        // The outputStream field should be cleared
        assertNull("outputStream should be set to null after close", appender.outputStream);
    }
}
