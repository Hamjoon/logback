package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_11_SDTest {

    /**
     * A minimal concrete subclass that exposes the protected
     * {@code writeByteArrayToOutputStreamWithPossibleFlush} method and allows us
     * to inject a mock {@link OutputStream}.
     */
    private static class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
        private final OutputStream mockStream;

        TestAppender(OutputStream mockStream) {
            this.mockStream = mockStream;
        }

        @Override
        protected OutputStream getOutputStream() {
            return mockStream;
        }

        /** expose the protected method for testing */
        void invokeWrite(byte[] bytes) throws IOException {
            writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }
    }

    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws IOException {
        // Prepare test data
        byte[] payload = "logback-test".getBytes(StandardCharsets.UTF_8);

        // --------------------------------------------------------------------
        // Scenario 1: immediateFlush = true  →  write + flush
        // --------------------------------------------------------------------
        OutputStream mockOut1 = mock(OutputStream.class);
        TestAppender appender1 = new TestAppender(mockOut1);
        appender1.setImmediateFlush(true); // enable flushing

        appender1.invokeWrite(payload);

        // verify that the exact byte array was written
        verify(mockOut1, times(1)).write(eq(payload));
        // verify that flush was invoked because immediateFlush is true
        verify(mockOut1, times(1)).flush();

        // --------------------------------------------------------------------
        // Scenario 2: immediateFlush = false →  write only, no flush
        // --------------------------------------------------------------------
        OutputStream mockOut2 = mock(OutputStream.class);
        TestAppender appender2 = new TestAppender(mockOut2);
        appender2.setImmediateFlush(false); // disable flushing

        appender2.invokeWrite(payload);

        // verify write happened
        verify(mockOut2, times(1)).write(eq(payload));
        // verify flush was NOT called
        verify(mockOut2, never()).flush();
    }
}
