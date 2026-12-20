package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_close_7_STest {

    @Test
    public void testClose() throws IOException {
        // ---------- normal (no‑exception) close ----------
        Context context = mock(Context.class);
        StatusManager statusManager = mock(StatusManager.class);
        when(context.getStatusManager()).thenReturn(statusManager);

        OutputStream underlying = mock(OutputStream.class);

        ResilientOutputStreamBase normalInstance = new ResilientOutputStreamBase() {
            @Override
            protected OutputStream getOutputStream() {
                return underlying;
            }

            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                // For this test we simply return the same mock stream.
                return underlying;
            }
        };
        normalInstance.setContext(context);

        // invoke close()
        normalInstance.close();

        // verify underlying stream was closed
        verify(underlying, times(1)).close();
        // verify an InfoStatus (or any Status that is an InfoStatus) was added
        verify(statusManager, times(1)).add(argThat((Status s) -> s instanceof InfoStatus));

        // ---------- exceptional close ----------
        OutputStream failing = mock(OutputStream.class);
        doThrow(new IOException("boom")).when(failing).close();

        ResilientOutputStreamBase failingInstance = new ResilientOutputStreamBase() {
            @Override
            protected OutputStream getOutputStream() {
                return failing;
            }

            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                // Not used in this test, but must be provided.
                return failing;
            }
        };
        failingInstance.setContext(context);

        // invoke close() – it should handle the exception internally
        failingInstance.close();

        // verify underlying stream was attempted to be closed
        verify(failing, times(1)).close();
        // verify an ErrorStatus (or any Status that is an ErrorStatus) was added
        verify(statusManager, times(1)).add(argThat((Status s) -> s instanceof ErrorStatus));
    }
}
