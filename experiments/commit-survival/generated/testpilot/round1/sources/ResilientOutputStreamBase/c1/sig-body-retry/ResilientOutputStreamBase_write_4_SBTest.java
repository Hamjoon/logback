package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Tests the {@link ResilientOutputStreamBase#write(int)} method.
 * The test covers the four logical branches:
 * <ul>
 *   <li>normal write succeeds</li>
 *   <li>normal write throws an {@code IOException}</li>
 *   <li>the stream is in error and recovery is attempted</li>
 *   <li>the stream is in error but recovery is deferred (too soon)</li>
 * </ul>
 */
public class ResilientOutputStreamBase_write_4_SBTest {

    /**
     * Concrete test subclass that exposes the protected hooks of
     * {@link ResilientOutputStreamBase} and allows us to inject mocks.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        // flags that record which protected callbacks were invoked
        boolean postSuccessfulWriteCalled = false;
        boolean postIOFailureCalled = false;
        boolean attemptRecoveryCalled = false;

        // controllable state
        private boolean presumedInError = false;
        private boolean tooSoon = false;   // controls the behaviour of isTooSoon()

        TestResilientOutputStream() {
            // a dummy context to satisfy the base class (not used in the test)
            setContext(Mockito.mock(Context.class));
        }

        /* -----------------------------------------------------------------
         *  Required abstract method from ResilientOutputStreamBase
         * ----------------------------------------------------------------- */
        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // Not used in these tests – return null.
            return null;
        }

        /* -----------------------------------------------------------------
         *  Hooks that the base class calls – we just record that they were
         *  invoked.
         * ----------------------------------------------------------------- */
        @Override
        public void start() {
            // no‑op for the test
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        @Override
        protected boolean isPresumedInError() {
            return presumedInError;
        }

        void setPresumedInError(boolean b) {
            this.presumedInError = b;
        }

        @Override
        public void postSuccessfulWrite() {
            postSuccessfulWriteCalled = true;
        }

        @Override
        public void postIOFailure(IOException e) {
            postIOFailureCalled = true;
        }

        @Override
        protected void attemptRecovery() {
            attemptRecoveryCalled = true;
        }

        // The original class delegates the “too‑soon” check to its
        // RecoveryCoordinator.  For the purpose of the test we expose a
        // protected hook that we can control.
        @Override
        protected boolean isTooSoon() {
            return tooSoon;
        }

        void setTooSoon(boolean b) {
            this.tooSoon = b;
        }

        // helpers to reset the callback flags between sub‑tests
        void resetFlags() {
            postSuccessfulWriteCalled = false;
            postIOFailureCalled = false;
            attemptRecoveryCalled = false;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // -----------------------------------------------------------------
        // Common test fixtures
        // -----------------------------------------------------------------
        TestResilientOutputStream ros = new TestResilientOutputStream();

        // The base class stores the underlying stream in a protected field
        // called “outputStream”.  Because the test lives in the same package
        // we can set it directly.
        OutputStream osMock = Mockito.mock(OutputStream.class);
        ros.outputStream = osMock;

        // -----------------------------------------------------------------
        // 1) Normal write succeeds
        // -----------------------------------------------------------------
        ros.setPresumedInError(false);
        ros.setTooSoon(false);          // irrelevant when not in error
        ros.resetFlags();

        ros.write('A'); // 0x41

        Mockito.verify(osMock, Mockito.times(1)).write('A');
        assertTrue("postSuccessfulWrite should be called on successful write",
                ros.postSuccessfulWriteCalled);
        assertFalse("postIOFailure must not be called on successful write",
                ros.postIOFailureCalled);
        assertFalse("attemptRecovery must not be called when not in error",
                ros.attemptRecoveryCalled);

        // -----------------------------------------------------------------
        // 2) Normal write throws IOException
        // -----------------------------------------------------------------
        Mockito.reset(osMock);
        Mockito.doThrow(new IOException("simulated")).when(osMock).write(Mockito.anyInt());

        ros.resetFlags();
        ros.write('B'); // 0x42

        Mockito.verify(osMock, Mockito.times(1)).write('B');
        assertFalse("postSuccessfulWrite must not be called after IOException",
                ros.postSuccessfulWriteCalled);
        assertTrue("postIOFailure must be called after IOException",
                ros.postIOFailureCalled);
        assertFalse("attemptRecovery must not be called when not in error",
                ros.attemptRecoveryCalled);

        // -----------------------------------------------------------------
        // 3) In error state, recovery is not too soon → attemptRecovery()
        // -----------------------------------------------------------------
        Mockito.reset(osMock);
        ros.setPresumedInError(true);
        ros.setTooSoon(false);          // recovery is allowed
        ros.resetFlags();

        ros.write('C'); // 0x43

        // No write should happen because we are already in error
        Mockito.verify(osMock, Mockito.never()).write(Mockito.anyInt());
        assertTrue("attemptRecovery should be invoked when in error and not too soon",
                ros.attemptRecoveryCalled);
        assertFalse("postSuccessfulWrite must not be called while in error",
                ros.postSuccessfulWriteCalled);
        assertFalse("postIOFailure must not be called while in error",
                ros.postIOFailureCalled);

        // -----------------------------------------------------------------
        // 4) In error state, recovery is too soon → no attemptRecovery()
        // -----------------------------------------------------------------
        Mockito.reset(osMock);
        ros.setPresumedInError(true);
        ros.setTooSoon(true);           // recovery deferred
        ros.resetFlags();

        ros.write('D'); // 0x44

        Mockito.verify(osMock, Mockito.never()).write(Mockito.anyInt());
        assertFalse("attemptRecovery must NOT be invoked when recovery is too soon",
                ros.attemptRecoveryCalled);
        assertFalse("postSuccessfulWrite must not be called while in error",
                ros.postSuccessfulWriteCalled);
        assertFalse("postIOFailure must not be called while in error",
                ros.postIOFailureCalled);
    }
}
