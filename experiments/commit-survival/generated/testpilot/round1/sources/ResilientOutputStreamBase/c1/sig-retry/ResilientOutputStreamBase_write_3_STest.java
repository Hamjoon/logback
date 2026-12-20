package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ResilientOutputStreamBase_write_3_STest {

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     * that writes to an in‑memory {@link ByteArrayOutputStream} and can be
     * forced to throw an {@link IOException} on write.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private boolean failOnWrite = false;
        private final Context context;
        private final StatusManager statusManager;

        TestResilientOutputStream() {
            this.context = Mockito.mock(Context.class);
            this.statusManager = Mockito.mock(StatusManager.class);
            Mockito.when(context.getStatusManager()).thenReturn(statusManager);
        }

        void setFailOnWrite(boolean fail) {
            this.failOnWrite = fail;
        }

        ByteArrayOutputStream getBaos() {
            return baos;
        }

        /* -------------------------------------------------------------
         *  Required abstract methods from ResilientOutputStreamBase
         * ------------------------------------------------------------- */

        @Override
        protected boolean openNewOutputStream() {
            // No real file handling is required for this test.
            return true;
        }

        @Override
        protected void closeOutputStream() {
            try {
                baos.close();
            } catch (IOException ignored) {
                // ignore – not relevant for the test
            }
        }

        @Override
        protected OutputStream getOutputStream() {
            if (failOnWrite) {
                return new OutputStream() {
                    @Override
                    public void write(int b) throws IOException {
                        throw new IOException("forced failure");
                    }

                    @Override
                    public void write(byte[] b, int off, int len) throws IOException {
                        throw new IOException("forced failure");
                    }
                };
            }
            return baos;
        }

        @Override
        public String getFileName() {
            return "testFile";
        }

        @Override
        public Context getContext() {
            return context;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // Arrange
        TestResilientOutputStream ros = new TestResilientOutputStream();
        byte[] payload = "logback".getBytes("UTF-8");

        // Act – successful write
        ros.write(payload, 0, payload.length);

        // Assert – data was written to the underlying ByteArrayOutputStream
        assertThat(ros.getBaos().toString("UTF-8"), is(equalTo("logback")));

        // No error status should have been recorded
        Mockito.verify(ros.statusManager, Mockito.never())
                .add(Mockito.isA(ErrorStatus.class));

        // Arrange – force the next write to fail
        ros.setFailOnWrite(true);

        // Act – write that triggers an IOException inside ResilientOutputStreamBase
        ros.write(payload, 0, payload.length);

        // Assert – an ErrorStatus must have been added to the StatusManager
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(ros.statusManager, Mockito.atLeastOnce()).add(captor.capture());

        boolean errorStatusSeen = captor.getAllValues().stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("IO failure"));
        assertTrue("An ErrorStatus with an IO failure message should have been recorded", errorStatusSeen);
    }
}
