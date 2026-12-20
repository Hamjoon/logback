package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import java.io.IOException;
import java.io.OutputStream;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_11_SDTest {

    /**
     * Verifies that {@code writeByteArrayToOutputStreamWithPossibleFlush} writes the supplied
     * byte array to the underlying {@link OutputStream} and flushes the stream only when
     * {@code immediateFlush} is {@code true}.
     */
    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws IOException {
        // --- arrange ---------------------------------------------------------
        // a mock OutputStream to capture interactions
        OutputStream mockOut = mock(OutputStream.class);

        // a concrete subclass exposing the protected method for testing
        class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
            void invokeWrite(byte[] bytes) throws IOException {
                writeByteArrayToOutputStreamWithPossibleFlush(bytes);
            }
        }

        TestAppender appender = new TestAppender();

        // inject the mock OutputStream
        appender.outputStream = mockOut;

        // sample payload
        byte[] payload = new byte[] { 10, 20, 30, 40 };

        // --- act & assert (immediateFlush = true) ----------------------------
        appender.immediateFlush = true;
        appender.invokeWrite(payload);

        // verify that write(byte[]) was called with the exact array
        verify(mockOut, times(1)).write(payload);
        // verify that flush() was called because immediateFlush is true
        verify(mockOut, times(1)).flush();

        // reset interactions for the next scenario
        reset(mockOut);

        // --- act & assert (immediateFlush = false) ---------------------------
        appender.immediateFlush = false;
        appender.invokeWrite(payload);

        // write must still happen
        verify(mockOut, times(1)).write(payload);
        // flush must NOT be called when immediateFlush is false
        verify(mockOut, never()).flush();
    }
}
