package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusManagerImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Closeable;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_closeOutputStream_6_SBDTest {

    /**
     * Verifies that {@link OutputStreamAppender#closeOutputStream()}:
     * <ul>
     *   <li>writes the encoder footer (i.e. calls {@code close()} on the encoder if it is {@link Closeable})</li>
     *   <li>closes the underlying {@link OutputStream}</li>
     *   <li>sets the internal {@code outputStream} reference to {@code null}</li>
     *   <li>does not add an {@link ch.qos.logback.core.status.ErrorStatus} when everything works</li>
     *   <li>is a no‑op when the {@code outputStream} is already {@code null}</li>
     * </ul>
     */
    @Test
    public void testCloseOutputStream() throws IOException {
        // -----------------------------------------------------------------
        // 1. Build a testable appender that exposes the protected method.
        // -----------------------------------------------------------------
        class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {
            void invokeCloseOutputStream() {
                super.closeOutputStream();
            }
        }

        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();

        // -----------------------------------------------------------------
        // 2. Prepare mocks: an OutputStream and an Encoder that also implements Closeable.
        // -----------------------------------------------------------------
        OutputStream mockOut = mock(OutputStream.class);
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = (Encoder<Object>) mock(Encoder.class, withSettings().extraInterfaces(Closeable.class));
        // make sure encoder.close() does not throw
        doNothing().when((Closeable) mockEncoder).close();

        // -----------------------------------------------------------------
        // 3. Wire the appender with a simple StatusManager to capture any error status.
        // -----------------------------------------------------------------
        StatusManager statusManager = new StatusManagerImpl();
        appender.setContext(new ContextBase() {
            @Override
            public StatusManager getStatusManager() {
                return statusManager;
            }
        });
        appender.setOutputStream(mockOut);
        appender.setEncoder(mockEncoder);

        // -----------------------------------------------------------------
        // 4. First close: everything should be closed and no error status added.
        // -----------------------------------------------------------------
        appender.invokeCloseOutputStream();

        // verify encoder footer written (close called)
        verify((Closeable) mockEncoder, times(1)).close();
        // verify stream closed
        verify(mockOut, times(1)).close();
        // internal reference cleared
        assertNull("outputStream should be cleared after close", appender.getOutputStream());

        // no error status should have been recorded
        List<Status> statuses = statusManager.getCopyOfStatusList();
        assertTrue("No error status expected", statuses.isEmpty());

        // -----------------------------------------------------------------
        // 5. Second close: outputStream is already null → nothing should happen.
        // -----------------------------------------------------------------
        // reset interactions to detect any unexpected calls
        reset(mockOut, mockEncoder);
        appender.invokeCloseOutputStream();

        // no further interactions
        verifyNoInteractions(mockOut);
        verifyNoInteractions(mockEncoder);
        // still no error status
        assertTrue("Still no error status after second close", statusManager.getCopyOfStatusList().isEmpty());
    }
}
