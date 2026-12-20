package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import java.io.IOException;
import java.io.OutputStream;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_11_SBDTest {

    /**
     * Subclass that exposes the protected {@code writeByteArrayToOutputStreamWithPossibleFlush}
     * method as a public one for testing.
     */
    private static class TestAppender extends OutputStreamAppender<Object> {
        // expose the protected method
        public void invokeWrite(byte[] bytes) throws IOException {
            writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }
    }

    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws Exception {
        // arrange
        byte[] payload = new byte[] { 10, 20, 30 };
        OutputStream mockOut = mock(OutputStream.class);
        TestAppender appender = new TestAppender();

        // configure the appender to use the mocked OutputStream
        appender.setOutputStream(mockOut);

        // ---- case 1: immediateFlush = true ----
        appender.setImmediateFlush(true);
        // act
        appender.invokeWrite(payload);
        // assert
        verify(mockOut, times(1)).write(payload);
        verify(mockOut, times(1)).flush();

        // reset interactions for the next case
        reset(mockOut);

        // ---- case 2: immediateFlush = false ----
        appender.setImmediateFlush(false);
        // act
        appender.invokeWrite(payload);
        // assert
        verify(mockOut, times(1)).write(payload);
        // flush must NOT be called
        verify(mockOut, never()).flush();
    }
}
