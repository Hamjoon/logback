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

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_write_4_STest {

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     * that writes to an in‑memory {@link ByteArrayOutputStream} and can be
     * forced to throw an {@link IOException} on write.
     */
    static class TestResilientOutputStream extends ResilientOutputStreamBase {
        final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        boolean failOnWrite = false;
        int openFileCalls = 0;

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            openFileCalls++;
            return new OutputStream() {
                @Override
                public void write(int b) throws IOException {
                    if (failOnWrite) {
                        throw new IOException("forced failure");
                    }
                    baos.write(b);
                }
            };
        }

        @Override
        protected String getDescription() {
            return "TestResilientOutputStream";
        }

        void setFailOnWrite(boolean fail) {
            this.failOnWrite = fail;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // Arrange – mock StatusManager to capture error statuses
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Context context = Mockito.mock(Context.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        TestResilientOutputStream ros = new TestResilientOutputStream();
        ros.setContext(context); // registers the mocked StatusManager

        // ---- Successful write -------------------------------------------------
        ros.write('A'); // ASCII 65
        assertEquals("Byte should be written on first successful call", 1, ros.baos.size());
        assertEquals("Written byte must match", (byte) 'A', ros.baos.toByteArray()[0]);

        // No error status must have been added yet
        Mockito.verify(statusManager, Mockito.never())
                .addStatus(Mockito.argThat(s -> s instanceof ErrorStatus));

        // ---- Simulated failure on write ---------------------------------------
        ros.setFailOnWrite(true);
        ros.write('B'); // should be swallowed and trigger an error status

        // Verify that exactly one ErrorStatus was added
        Mockito.verify(statusManager, Mockito.times(1))
                .addStatus(Mockito.argThat(s -> s instanceof ErrorStatus));

        // The underlying stream should have been cleared (null) after the failure.
        // The next successful write must cause openNewOutputStream() to be invoked again.
        ros.setFailOnWrite(false);
        ros.write('C');

        // Verify that only the successful bytes are present (A and C)
        assertEquals("Two successful bytes should be present", 2, ros.baos.size());
        byte[] data = ros.baos.toByteArray();
        assertEquals((byte) 'A', data[0]);
        assertEquals((byte) 'C', data[1]);

        // openNewOutputStream() should have been called twice: once initially, once after the failure
        assertEquals("openNewOutputStream should be called twice (initial + recovery)",
                2, ros.openFileCalls);
    }
}
