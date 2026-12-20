package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code write(int)} method of {@link ResilientOutputStreamBase}.
 */
public class ResilientOutputStreamBase_write_4_STest {

    /**
     * Verifies that a write that triggers an {@link IOException} is handled by
     * {@link ResilientOutputStreamBase#write(int)}: the underlying stream is
     * invoked, the exception is caught, and an {@link ErrorStatus} is added to
     * the {@link StatusManager}.
     */
    @Test
    public void testWrite() throws Exception {
        // ----- Mocks ---------------------------------------------------------
        // Mock the underlying OutputStream – it will throw on write(int)
        OutputStream failingOs = mock(OutputStream.class);
        doThrow(new IOException("simulated failure")).when(failingOs).write(anyInt());

        // Mock the StatusManager to capture added statuses
        StatusManager statusManager = mock(StatusManager.class);

        // Mock the Context to return the mocked StatusManager
        Context context = mock(Context.class);
        when(context.getStatusManager()).thenReturn(statusManager);

        // ----- Concrete ResilientOutputStreamBase -----------------------------
        // Minimal concrete implementation needed for the test
        class TestResilientOutputStream extends ResilientOutputStreamBase {
            @Override
            protected OutputStream openFile() throws IOException {
                // Return the failing stream
                return failingOs;
            }

            @Override
            protected void closeOutputStream() {
                // No‑op for the test
            }

            @Override
            protected String getFileName() {
                return "dummy.log";
            }
        }

        // ----- Exercise -------------------------------------------------------
        TestResilientOutputStream ros = new TestResilientOutputStream();
        ros.setContext(context);   // inject mocked context
        ros.start();               // triggers openFile() → sets outputStream

        // The call under test – should NOT propagate the IOException
        ros.write(0x5A);

        // ----- Verify ---------------------------------------------------------
        // 1. The underlying stream's write(int) was invoked exactly once
        verify(failingOs, times(1)).write(0x5A);

        // 2. An ErrorStatus was added to the StatusManager
        verify(statusManager, times(1)).add(argThat(new ArgumentMatcher<Status>() {
            @Override
            public boolean matches(Status status) {
                return status instanceof ErrorStatus
                        && status.getMessage().contains("simulated failure");
            }
        }));
    }
}
