package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_flush_5_SBTest {

    /**
     * Tests that {@link ResilientOutputStreamBase#flush()} delegates to the underlying
     * {@code OutputStream} and correctly invokes the success or failure hooks.
     *
     * The test covers two situations in a single method:
     * <ul>
     *   <li>Flush succeeds – {@code postSuccessfulWrite()} must be called.</li>
     *   <li>Flush throws {@link IOException} – {@code postIOFailure(IOException)} must be called.</li>
     * </ul>
     */
    @Test
    public void testFlush() throws Exception {
        // ---------- SUCCESS CASE ----------
        // Mock an OutputStream whose flush() succeeds.
        OutputStream successfulOs = Mockito.mock(OutputStream.class);
        TestResilientOutputStream rosSuccess = new TestResilientOutputStream(successfulOs);

        // Invoke flush – should call the underlying stream and the success hook.
        rosSuccess.flush();

        // Verify delegation and hook invocation.
        Mockito.verify(successfulOs, Mockito.times(1)).flush();
        assertTrue("postSuccessfulWrite should have been called", rosSuccess.successfulWriteCalled);
        assertFalse("postIOFailure should NOT have been called", rosSuccess.ioFailureCalled);

        // Reset flags for the failure case.
        rosSuccess.resetFlags();

        // ---------- FAILURE CASE ----------
        // Mock an OutputStream whose flush() throws an IOException.
        OutputStream failingOs = Mockito.mock(OutputStream.class);
        IOException ioException = new IOException("simulated failure");
        Mockito.doThrow(ioException).when(failingOs).flush();

        // Replace the underlying stream.
        rosSuccess.setOutputStream(failingOs);

        // Invoke flush – should catch the exception and call the failure hook.
        rosSuccess.flush();

        // Verify delegation and hook invocation.
        Mockito.verify(failingOs, Mockito.times(1)).flush();
        assertFalse("postSuccessfulWrite should NOT have been called on failure", rosSuccess.successfulWriteCalled);
        assertTrue("postIOFailure should have been called", rosSuccess.ioFailureCalled);
        assertSame("The exception passed to postIOFailure should be the one thrown by flush",
                ioException, rosSuccess.caughtException);
    }

    /**
     * Minimal concrete subclass of {@link ResilientOutputStreamBase} that records
     * calls to the protected hook methods.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        boolean successfulWriteCalled = false;
        boolean ioFailureCalled = false;
        IOException caughtException = null;

        TestResilientOutputStream(OutputStream os) {
            this.os = os;
        }

        /** Allows the test to replace the underlying stream between scenarios. */
        void setOutputStream(OutputStream os) {
            this.os = os;
        }

        /** Reset the flags between the two sub‑tests. */
        void resetFlags() {
            successfulWriteCalled = false;
            ioFailureCalled = false;
            caughtException = null;
        }

        @Override
        public void postSuccessfulWrite() {
            successfulWriteCalled = true;
        }

        @Override
        public void postIOFailure(IOException e) {
            ioFailureCalled = true;
            caughtException = e;
        }

        /**
         * The abstract base class requires an implementation that creates a new
         * {@link OutputStream} when recovery is needed. For the purpose of this
         * test we simply return the current {@code os} field.
         */
        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            return this.os;
        }

        // The abstract class also implements {@link ch.qos.logback.core.spi.ContextAware},
        // so we need to provide the Context‑related methods.
        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void setContext(Context context) {
            // no‑op for the test
        }

        @Override
        public void start() {
            // no‑op for the test
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public StatusManager getStatusManager() {
            return null;
        }
    }
}
