package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.assertArrayEquals;
import static org.mockito.ArgumentMatchers.argThat;

/**
 * Tests {@link ResilientOutputStreamBase#write(byte[], int, int)}.
 */
public class ResilientOutputStreamBase_write_3_STest {

    /**
     * Verifies that a normal write succeeds and that a write that throws an {@link IOException}
     * results in an {@link ErrorStatus} being added to the {@link StatusManager}.
     */
    @Test
    public void testWrite() throws Exception {
        // --------------------------------------------------------------------
        // Common mocks
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // --------------------------------------------------------------------
        // 1) Successful write
        // --------------------------------------------------------------------
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestResilientOutputStream successStream = new TestResilientOutputStream(baos);
        successStream.setContext(mockContext);
        successStream.openFile();                     // initialise the underlying stream

        byte[] payload = "hello‑world".getBytes("UTF-8");
        successStream.write(payload, 0, payload.length);

        // the bytes must have been written unchanged
        assertArrayEquals(payload, baos.toByteArray());

        // no error status should have been recorded for the successful case
        Mockito.verify(mockStatusManager, Mockito.never()).addStatus(Mockito.any(ErrorStatus.class));

        // --------------------------------------------------------------------
        // 2) Write that triggers an IOException
        // --------------------------------------------------------------------
        // reset the mock to forget interactions from the successful part
        Mockito.reset(mockStatusManager);

        OutputStream failingOs = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("simulated failure");
            }

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                throw new IOException("simulated failure");
            }
        };

        TestResilientOutputStream failingStream = new TestResilientOutputStream(failingOs);
        failingStream.setContext(mockContext);
        failingStream.openFile();                     // will set the failing output stream

        // invoke the method under test – it should swallow the exception and log an error
        failingStream.write(payload, 0, payload.length);

        // verify that an ErrorStatus containing a hint about an I/O failure was added
        Mockito.verify(mockStatusManager).addStatus(argThat(new ArgumentMatcher<Status>() {
            @Override
            public boolean matches(Status status) {
                if (!(status instanceof ErrorStatus)) {
                    return false;
                }
                String msg = status.getMessage();
                return msg != null && msg.toLowerCase().contains("io") && msg.toLowerCase().contains("failure");
            }
        }));
    }

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     * that simply forwards to a supplied {@link OutputStream}.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        private final OutputStream delegate;

        TestResilientOutputStream(OutputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        protected void openFile() throws IOException {
            // Directly install the supplied delegate as the underlying stream.
            setOutputStream(delegate);
        }

        @Override
        public void close() {
            // No‑op for the test – we do not need to close the delegate.
        }
    }
}
