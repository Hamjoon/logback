package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Tests for {@link ResilientOutputStreamBase#write(int)}.
 */
public class ResilientOutputStreamBase_write_4_SBTest {

    /**
     * A concrete test subclass that lets us control the error state and observe
     * calls to the protected hook methods.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        // controllable flags
        private boolean presumedInError;
        boolean postSuccessfulWriteCalled = false;
        boolean postIOFailureCalled = false;
        boolean attemptRecoveryCalled = false;

        TestResilientOutputStreamBase(OutputStream os,
                                      ResilientOutputStreamBase.RecoveryCoordinator rc) {
            this.os = os;                     // protected field in the base class
            this.recoveryCoordinator = rc;   // protected field in the base class
        }

        // allow the test to toggle the error state
        void setPresumedInError(boolean b) {
            this.presumedInError = b;
        }

        @Override
        protected boolean isPresumedInError() {
            return presumedInError;
        }

        @Override
        protected void postSuccessfulWrite() {
            postSuccessfulWriteCalled = true;
        }

        @Override
        protected void postIOFailure(IOException e) {
            postIOFailureCalled = true;
        }

        @Override
        protected void attemptRecovery() {
            attemptRecoveryCalled = true;
        }

        // The abstract methods from the parent that are not relevant for this test
        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        @Override
        public boolean isStarted() { return true; }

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
        public void addStatusListener(ch.qos.logback.core.spi.StatusListener listener) { /* no‑op */ }

        @Override
        public void removeStatusListener(ch.qos.logback.core.spi.StatusListener listener) { /* no‑op */ }

        @Override
        public StatusManager getStatusManager() { return null; }
    }

    @Test
    public void testWrite() throws Exception {
        // --------------------------------------------------------------------
        // Scenario 1: normal write (no error state)
        // --------------------------------------------------------------------
        OutputStream mockOs = Mockito.mock(OutputStream.class);
        ResilientOutputStreamBase.RecoveryCoordinator mockRc =
                Mockito.mock(ResilientOutputStreamBase.RecoveryCoordinator.class);
        // recovery coordinator should not be consulted when not in error
        Mockito.when(mockRc.isTooSoon()).thenReturn(false);

        TestResilientOutputStreamBase stream = new TestResilientOutputStreamBase(mockOs, mockRc);
        stream.setPresumedInError(false); // not in error

        stream.write(0x5A); // write a byte

        // underlying stream should receive the byte
        Mockito.verify(mockOs, Mockito.times(1)).write(0x5A);
        // postSuccessfulWrite hook must have been called
        assertTrue("postSuccessfulWrite should be called", stream.postSuccessfulWriteCalled);
        // no recovery attempt should have been made
        assertFalse("attemptRecovery must not be called", stream.attemptRecoveryCalled);
        // no failure hook should be called
        assertFalse("postIOFailure must not be called", stream.postIOFailureCalled);

        // --------------------------------------------------------------------
        // Scenario 2: error state, recovery coordinator says it's ok to try
        // --------------------------------------------------------------------
        OutputStream mockOs2 = Mockito.mock(OutputStream.class);
        ResilientOutputStreamBase.RecoveryCoordinator mockRc2 =
                Mockito.mock(ResilientOutputStreamBase.RecoveryCoordinator.class);
        Mockito.when(mockRc2.isTooSoon()).thenReturn(false);

        TestResilientOutputStreamBase errorStream = new TestResilientOutputStreamBase(mockOs2, mockRc2);
        errorStream.setPresumedInError(true); // simulate error condition

        errorStream.write(0x7F); // attempt to write while in error

        // underlying stream must NOT be written to
        Mockito.verify(mockOs2, Mockito.never()).write(Mockito.anyInt());
        // attemptRecovery should be invoked because isTooSoon() is false
        assertTrue("attemptRecovery should be called when in error and not too soon",
                errorStream.attemptRecoveryCalled);
        // postSuccessfulWrite and postIOFailure must not be called
        assertFalse("postSuccessfulWrite must not be called in error path", errorStream.postSuccessfulWriteCalled);
        assertFalse("postIOFailure must not be called in error path", errorStream.postIOFailureCalled);
    }
}
