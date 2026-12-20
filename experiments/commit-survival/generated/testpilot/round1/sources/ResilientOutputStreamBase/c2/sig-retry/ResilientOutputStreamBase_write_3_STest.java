package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.assertArrayEquals;

/**
 * Tests for {@link ResilientOutputStreamBase#write(byte[], int, int)}.
 */
public class ResilientOutputStreamBase_write_3_STest {

    @Test
    public void testWrite() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – common test fixtures
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        byte[] payload = "logback".getBytes("UTF-8");

        // --------------------------------------------------------------------
        // 1) Normal write – data should be passed through unchanged
        // --------------------------------------------------------------------
        ByteArrayOutputStream goodSink = new ByteArrayOutputStream();
        TestResilientOutputStream normalStream = new TestResilientOutputStream(goodSink);
        normalStream.setContext(mockContext);               // inject context
        normalStream.write(payload, 0, payload.length);    // invoke method under test

        assertArrayEquals("The bytes written to the underlying stream must match the input",
                payload, goodSink.toByteArray());

        // No error status must have been recorded
        Mockito.verify(mockStatusManager, Mockito.never())
                .add(Mockito.<Status>argThat(s -> s instanceof ErrorStatus));

        // --------------------------------------------------------------------
        // 2) Exceptional write – underlying stream throws IOException
        // --------------------------------------------------------------------
        OutputStream failingSink = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("simulated failure"))
                .when(failingSink).write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        TestResilientOutputStream failingStream = new TestResilientOutputStream(failingSink);
        failingStream.setContext(mockContext); // reuse same context
        // reset interactions on the status manager so we can verify only this call
        Mockito.reset(mockStatusManager);

        failingStream.write(payload, 0, payload.length); // should handle the exception internally

        // Verify that an ErrorStatus containing a helpful message was added
        Mockito.verify(mockStatusManager).add(Mockito.<Status>argThat(status ->
                status instanceof ErrorStatus &&
                ((ErrorStatus) status).getMessage().contains("Failed to write")));
    }

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     * that allows us to inject a pre‑configured {@link OutputStream}.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        private final OutputStream delegate;

        TestResilientOutputStream(OutputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        protected void openFile() throws IOException {
            // Directly use the supplied delegate as the underlying stream.
            this.outputStream = delegate;
        }

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // For the purpose of the test we simply return the same delegate.
            return delegate;
        }

        @Override
        public void close() throws IOException {
            // Close the delegate if it is still open, then perform the usual cleanup.
            if (outputStream != null) {
                outputStream.close();
            }
            super.close();
        }
    }
}
