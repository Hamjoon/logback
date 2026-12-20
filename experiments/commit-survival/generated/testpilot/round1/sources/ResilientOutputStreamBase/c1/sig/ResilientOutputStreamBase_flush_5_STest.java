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
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_flush_5_STest {

    /**
     * Verifies that {@link ResilientOutputStreamBase#flush()} behaves correctly in the
     * happy‑path (no exception) and in the error case (IOException). In the error case
     * an {@link ErrorStatus} must be added to the {@link StatusManager} obtained from the
     * {@link Context}.
     */
    @Test
    public void testFlush() throws Exception {
        // ----- mocks -----------------------------------------------------------
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        OutputStream mockOut = mock(OutputStream.class);
        // first call succeeds, second call throws IOException
        doNothing()
                .doThrow(new IOException("simulated flush failure"))
                .when(mockOut).flush();

        // ----- concrete ResilientOutputStreamBase implementation ---------------
        class TestResilientOutputStream extends ResilientOutputStreamBase {
            private final OutputStream delegate;

            TestResilientOutputStream(Context ctx, OutputStream delegate) {
                setContext(ctx);
                this.delegate = delegate;
                // initialise the protected field used by the base class
                this.outputStream = delegate;
            }

            @Override
            protected OutputStream openOutputStream() throws IOException {
                return delegate;
            }

            @Override
            protected void closeOutputStream() throws IOException {
                // no‑op for the test
            }

            @Override
            public String getDescription() {
                return "TestResilientOutputStream";
            }
        }

        TestResilientOutputStream ros = new TestResilientOutputStream(mockContext, mockOut);

        // ----- 1) successful flush --------------------------------------------
        ros.flush(); // should invoke mockOut.flush() without exception
        // no status must have been added
        verify(mockStatusManager, never()).addStatus(any(Status.class));

        // ----- 2) flush that throws IOException ---------------------------------
        ros.flush(); // second call triggers the IOException
        // an ErrorStatus must be added
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).addStatus(captor.capture());

        Status captured = captor.getValue();
        assertTrue("Captured status should be an ErrorStatus", captured instanceof ErrorStatus);
        assertTrue("Error message should mention flushing",
                captured.getMessage().toLowerCase().contains("flush"));
        assertTrue("Error should contain the original exception",
                captured.getThrowable() instanceof IOException);
        assertEquals("Exception message should be propagated",
                "simulated flush failure", captured.getThrowable().getMessage());
    }
}
