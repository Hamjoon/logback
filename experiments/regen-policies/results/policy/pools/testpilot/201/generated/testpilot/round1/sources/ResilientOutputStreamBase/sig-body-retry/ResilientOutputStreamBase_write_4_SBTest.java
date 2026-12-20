package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.StatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Tests the {@link ResilientOutputStreamBase#write(int)} method.
 * The test covers the normal write path as well as the error‑recovery path.
 */
public class ResilientOutputStreamBase_write_4_SBTest {

    /**
     * Concrete test implementation that records calls to the protected hooks
     * used by {@code write(int)}.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        boolean successfulWriteCalled = false;
        boolean ioFailureCalled = false;
        boolean attemptRecoveryCalled = false;
        private boolean presumedInError = false;

        TestResilientOutputStream(RecoveryCoordinator rc) {
            // use the public setter – the field itself is private in the base class
            setRecoveryCoordinator(rc);
            // the underlying stream is protected in the base class, so we can assign it directly
            this.os = baos;
        }

        void setPresumedInError(boolean b) {
            this.presumedInError = b;
        }

        @Override
        protected boolean isPresumedInError() {
            return presumedInError;
        }

        @Override
        public void setPresumedInError(boolean b) {
            // the base class also defines a public setter; delegate to our field
            this.presumedInError = b;
        }

        @Override
        public void postSuccessfulWrite() {
            successfulWriteCalled = true;
        }

        @Override
        public void postIOFailure(IOException e) {
            ioFailureCalled = true;
        }

        @Override
        protected void attemptRecovery() {
            attemptRecoveryCalled = true;
        }

        // -----------------------------------------------------------------
        // Abstract methods required by ResilientOutputStreamBase – they are
        // not used in this test, so they are simple no‑ops.
        // -----------------------------------------------------------------
        @Override
        protected void openFile() throws IOException { /* no‑op */ }

        @Override
        protected void closeOutputStream() throws IOException { /* no‑op */ }

        @Override
        protected void openNewOutputStream() throws IOException { /* no‑op */ }

        // -----------------------------------------------------------------
        // Minimal ContextAware implementation – the test does not depend on
        // any of these behaviours.
        // -----------------------------------------------------------------
        @Override
        public void setContext(Context context) { /* no‑op */ }

        @Override
        public Context getContext() { return null; }

        @Override
        public void addStatus(Status status) { /* no‑op */ }

        @Override
        public void addInfo(String msg) { /* no‑op */ }

        @Override
        public void addInfo(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public void addWarn(String msg) { /* no‑op */ }

        @Override
        public void addWarn(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public void addError(String msg) { /* no‑op */ }

        @Override
        public void addError(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public void addStatusListener(StatusListener listener) { /* no‑op */ }

        @Override
        public void removeStatusListener(StatusListener listener) { /* no‑op */ }

        @Override
        public void setName(String name) { /* no‑op */ }

        @Override
        public String getName() { return null; }

        @Override
        public void setStatusManager(StatusManager statusManager) { /* no‑op */ }

        @Override
        public StatusManager getStatusManager() { return null; }
    }

    @Test
    public void testWrite() throws Exception {
        // -------------------------------------------------
        // 1. Normal write – no error, successful write path
        // -------------------------------------------------
        RecoveryCoordinator rcNormal = Mockito.mock(RecoveryCoordinator.class);
        TestResilientOutputStream normal = new TestResilientOutputStream(rcNormal);
        normal.setPresumedInError(false);               // not in error state
        normal.write('A');                               // write a single byte

        assertEquals("Byte should have been written to the underlying stream",
                1, normal.baos.size());
        assertEquals("Written byte must match the input",
                (byte) 'A', normal.baos.toByteArray()[0]);
        assertTrue("postSuccessfulWrite() must have been invoked",
                normal.successfulWriteCalled);
        assertFalse("postIOFailure() must NOT have been invoked",
                normal.ioFailureCalled);
        assertFalse("attemptRecovery() must NOT have been invoked",
                normal.attemptRecoveryCalled);

        // -------------------------------------------------
        // 2. Error state – recovery is allowed (isTooSoon = false)
        // -------------------------------------------------
        RecoveryCoordinator rcRecover = Mockito.mock(RecoveryCoordinator.class);
        Mockito.when(rcRecover.isTooSoon()).thenReturn(false);
        TestResilientOutputStream errorRecover = new TestResilientOutputStream(rcRecover);
        errorRecover.setPresumedInError(true);          // simulate error state
        errorRecover.write('B');                         // attempt to write

        assertEquals("No bytes should be written while in error state",
                0, errorRecover.baos.size());
        assertFalse("postSuccessfulWrite() must NOT have been invoked",
                errorRecover.successfulWriteCalled);
        assertFalse("postIOFailure() must NOT have been invoked",
                errorRecover.ioFailureCalled);
        assertTrue("attemptRecovery() must have been invoked",
                errorRecover.attemptRecoveryCalled);
        Mockito.verify(rcRecover).isTooSoon();

        // -------------------------------------------------
        // 3. Error state – recovery is throttled (isTooSoon = true)
        // -------------------------------------------------
        RecoveryCoordinator rcTooSoon = Mockito.mock(RecoveryCoordinator.class);
        Mockito.when(rcTooSoon.isTooSoon()).thenReturn(true);
        TestResilientOutputStream errorTooSoon = new TestResilientOutputStream(rcTooSoon);
        errorTooSoon.setPresumedInError(true);
        errorTooSoon.write('C');

        assertEquals("Still no bytes should be written",
                0, errorTooSoon.baos.size());
        assertFalse("postSuccessfulWrite() must NOT have been invoked",
                errorTooSoon.successfulWriteCalled);
        assertFalse("postIOFailure() must NOT have been invoked",
                errorTooSoon.ioFailureCalled);
        assertFalse("attemptRecovery() must NOT have been invoked when isTooSoon() is true",
                errorTooSoon.attemptRecoveryCalled);
        Mockito.verify(rcTooSoon).isTooSoon();
    }
}
