package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link ResilientOutputStreamBase#flush()} method.
 */
public class ResilientOutputStreamBase_flush_5_STest {

    /**
     * Verifies that {@code flush()} delegates to the underlying {@link OutputStream}
     * and that an {@link ErrorStatus} is recorded when the underlying stream throws
     * an {@link IOException}.
     */
    @Test
    public void testFlush() throws Exception {
        // ----- Mocks ---------------------------------------------------------
        OutputStream mockOut = mock(OutputStream.class);
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ----- Concrete test class -------------------------------------------
        class TestResilientOutputStream extends ResilientOutputStreamBase {
            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                return mockOut;
            }
        }

        TestResilientOutputStream ros = new TestResilientOutputStream();
        ros.setContext(mockContext);
        ros.start();                     // opens the mock OutputStream

        // ----- Normal flush (no exception) -----------------------------------
        // make flush a no‑op
        doNothing().when(mockOut).flush();

        ros.flush();                     // should simply delegate
        verify(mockOut, times(1)).flush();
        // no error status should have been added
        verify(mockStatusManager, never()).add(Mockito.any(Status.class));

        // reset interactions for the next part
        reset(mockOut, mockStatusManager);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        ros.setContext(mockContext);     // re‑inject context after reset

        // ----- Flush that throws IOException ---------------------------------
        IOException boom = new IOException("boom");
        doThrow(boom).when(mockOut).flush();

        ros.flush();                     // should catch the exception and log an ErrorStatus

        verify(mockOut, times(1)).flush();

        // capture the status that was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertThat(captured, instanceOf(ErrorStatus.class));
        assertThat(captured.getMessage(), containsString("IO failure while flushing"));
        assertThat(captured.getThrowable(), sameInstance(boom));
    }
}
