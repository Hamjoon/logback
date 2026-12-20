package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_12_SBTest {

    /**
     * Tests that {@code writeByteArrayToOutputStreamWithPossibleFlush} writes the supplied
     * byte array to the underlying {@link OutputStream} and flushes it only when
     * {@code immediateFlush} is {@code true}.
     *
     * The test covers both the {@code true} and {@code false} branches in a single
     * {@code @Test} method as required.
     */
    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws IOException {
        // Arrange – a mock OutputStream that records interactions
        OutputStream mockOs = mock(OutputStream.class);
        byte[] payload = "logback-test".getBytes(StandardCharsets.UTF_8);

        // A concrete subclass that exposes the protected method for testing
        class TestableAppender extends OutputStreamAppender<Object> {
            TestableAppender(OutputStream os) {
                // Directly initialise the protected field used by the method under test
                this.outputStream = os;
            }

            // Public wrapper to invoke the protected method
            void invokeWrite(byte[] bytes) throws IOException {
                writeByteArrayToOutputStreamWithPossibleFlush(bytes);
            }
        }

        // -----------------------------------------------------------------
        // 1. immediateFlush == true  → write + flush
        // -----------------------------------------------------------------
        TestableAppender appenderFlush = new TestableAppender(mockOs);
        appenderFlush.setImmediateFlush(true); // enable flushing

        // Act
        appenderFlush.invokeWrite(payload);

        // Assert
        verify(mockOs, times(1)).write(payload);
        verify(mockOs, times(1)).flush();

        // Reset interactions for the next scenario
        reset(mockOs);

        // -----------------------------------------------------------------
        // 2. immediateFlush == false → write only, no flush
        // -----------------------------------------------------------------
        TestableAppender appenderNoFlush = new TestableAppender(mockOs);
        appenderNoFlush.setImmediateFlush(false); // disable flushing

        // Act
        appenderNoFlush.invokeWrite(payload);

        // Assert
        verify(mockOs, times(1)).write(payload);
        verify(mockOs, never()).flush();
    }
}
