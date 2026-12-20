package ch.qos.logback.core.recovery;

import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Tests the {@link ResilientOutputStreamBase#flush()} implementation.
 */
public class ResilientOutputStreamBase_flush_5_SBTest {

    /**
     * A minimal concrete subclass that records calls to the protected
     * {@code postSuccessfulWrite()} and {@code postIOFailure(IOException)} hooks.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        boolean successfulWriteCalled = false;
        IOException ioFailure = null;

        /** No‑op implementation required by the abstract base class. */
        @Override
        public void openNewOutputStream() throws IOException {
            // intentionally left blank for the test
        }

        /** Override to avoid the default close behaviour during the test. */
        @Override
        protected void closeOutputStream() {
            // intentionally left blank for the test
        }

        /** Capture successful‑write notifications. */
        @Override
        public void postSuccessfulWrite() {
            successfulWriteCalled = true;
        }

        /** Capture I/O failure notifications. */
        @Override
        public void postIOFailure(IOException e) {
            ioFailure = e;
        }
    }

    @Test
    public void testFlush() throws Exception {
        // ---------- Scenario 1: successful flush ----------
        OutputStream normalOs = Mockito.mock(OutputStream.class);
        // default behaviour of mock.flush() is to do nothing (i.e. succeed)

        TestResilientOutputStream stream1 = new TestResilientOutputStream();
        // Directly assign the protected field (accessible from the subclass)
        stream1.os = normalOs;

        stream1.flush();

        // Verify that the underlying OutputStream.flush() was invoked
        Mockito.verify(normalOs, Mockito.times(1)).flush();
        // Verify that the successful‑write hook was called and no failure recorded
        assertTrue("postSuccessfulWrite should have been called", stream1.successfulWriteCalled);
        assertNull("No IOException should have been recorded", stream1.ioFailure);

        // ---------- Scenario 2: IOException during flush ----------
        OutputStream failingOs = Mockito.mock(OutputStream.class);
        IOException expectedException = new IOException("boom");
        Mockito.doThrow(expectedException).when(failingOs).flush();

        TestResilientOutputStream stream2 = new TestResilientOutputStream();
        stream2.os = failingOs;

        stream2.flush();

        // Verify that flush() was attempted on the failing stream
        Mockito.verify(failingOs, Mockito.times(1)).flush();
        // The successful‑write hook must NOT have been called
        assertFalse("postSuccessfulWrite must not be called on failure", stream2.successfulWriteCalled);
        // The failure hook must have captured the exact exception
        assertNotNull("postIOFailure should have recorded an exception", stream2.ioFailure);
        assertEquals("Exception message must match", "boom", stream2.ioFailure.getMessage());
    }
}
