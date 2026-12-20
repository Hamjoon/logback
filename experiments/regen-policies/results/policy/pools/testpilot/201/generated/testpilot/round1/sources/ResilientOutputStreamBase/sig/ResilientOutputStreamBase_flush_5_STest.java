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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ResilientOutputStreamBase_flush_5_STest {

    @Test
    public void testFlush() throws Exception {
        // ---------- successful flush ----------
        OutputStream okOut = Mockito.mock(OutputStream.class);
        Context ctx = Mockito.mock(Context.class);
        StatusManager sm = Mockito.mock(StatusManager.class);
        Mockito.when(ctx.getStatusManager()).thenReturn(sm);

        TestResilientOutputStream rosOk = new TestResilientOutputStream(okOut);
        rosOk.setContext(ctx);
        rosOk.start();                     // opens the stream
        Mockito.reset(sm);                  // ignore any status added during start

        rosOk.flush();

        // verify that the underlying stream was flushed and no error status was added
        Mockito.verify(okOut, Mockito.times(1)).flush();
        Mockito.verify(sm, Mockito.never()).add(Mockito.any(Status.class));

        // ---------- flush that throws IOException ----------
        OutputStream badOut = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom")).when(badOut).flush();

        TestResilientOutputStream rosBad = new TestResilientOutputStream(badOut);
        rosBad.setContext(ctx);
        rosBad.start();                    // opens the stream
        Mockito.reset(sm);                  // ignore any status added during start

        rosBad.flush();

        // capture the status that should have been added because of the exception
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(sm, Mockito.times(1)).add(captor.capture());

        Status captured = captor.getValue();
        assertThat(captured, instanceOf(ErrorStatus.class));
        assertThat(captured.getMessage(), containsString("Failed to flush"));
        assertThat(captured.getThrowable(), instanceOf(IOException.class));
        assertThat(captured.getThrowable().getMessage(), is("boom"));
    }

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     * that delegates to a supplied {@link OutputStream}.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        private final OutputStream delegate;

        TestResilientOutputStream(OutputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        protected OutputStream openFile() throws IOException {
            return delegate;
        }

        @Override
        protected void closeOutputStream() {
            // no‑op for the test
        }

        @Override
        public String getDescription() {
            return "TestResilientOutputStream";
        }
    }
}
