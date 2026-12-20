package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_write_3_SBTest {

    /**
     * A concrete testable subclass of {@link ResilientOutputStreamBase}.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        // controllable flags
        boolean presumedInError = false;
        boolean postSuccessCalled = false;
        boolean postFailureCalled = false;

        // the underlying stream that will be returned by openNewOutputStream()
        private final OutputStream underlying;

        TestResilientOutputStream(OutputStream os, RecoveryCoordinator rc) {
            this.underlying = os;
            // the superclass fields are private – set them via reflection
            try {
                Field osField = ResilientOutputStreamBase.class.getDeclaredField("os");
                osField.setAccessible(true);
                osField.set(this, os);

                Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
                rcField.setAccessible(true);
                rcField.set(this, rc);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // simply return the stream supplied at construction time
            return underlying;
        }

        @Override
        protected boolean isPresumedInError() {
            return presumedInError;
        }

        @Override
        protected void postSuccessfulWrite() {
            postSuccessCalled = true;
        }

        @Override
        protected void postIOFailure(IOException e) {
            postFailureCalled = true;
        }

        // expose the underlying stream for the test (optional)
        OutputStream getUnderlyingStream() {
            return underlying;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // --------------------------------------------------------------------
        // 1. Normal successful write
        // --------------------------------------------------------------------
        ByteArrayOutputStream baosSuccess = new ByteArrayOutputStream();
        RecoveryCoordinator rcSuccess = Mockito.mock(RecoveryCoordinator.class);
        TestResilientOutputStream rosSuccess = new TestResilientOutputStream(baosSuccess, rcSuccess);
        rosSuccess.presumedInError = false; // normal state

        byte[] data = new byte[]{10, 20, 30};
        rosSuccess.write(data, 0, data.length);

        // verify bytes were written
        assertArrayEquals(data, baosSuccess.toByteArray());
        // verify post‑write hook was called and no recovery was attempted
        assertTrue("postSuccessfulWrite should have been called", rosSuccess.postSuccessCalled);
        assertFalse("postIOFailure must not be called on successful write", rosSuccess.postFailureCalled);
        Mockito.verify(rcSuccess, Mockito.never()).attemptRecovery(Mockito.any());

        // --------------------------------------------------------------------
        // 2. Write that triggers an IOException
        // --------------------------------------------------------------------
        OutputStream failingOs = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced failure");
            }

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                throw new IOException("forced failure");
            }
        };
        RecoveryCoordinator rcFail = Mockito.mock(RecoveryCoordinator.class);
        TestResilientOutputStream rosFail = new TestResilientOutputStream(failingOs, rcFail);
        rosFail.presumedInError = false; // not in error yet

        try {
            rosFail.write(data, 0, data.length);
        } catch (IOException ignored) {
            // the base class swallows the exception, so this block should never be reached
        }

        // verify that the failure hook was invoked and no successful‑write hook
        assertTrue("postIOFailure should have been called after IOException", rosFail.postFailureCalled);
        assertFalse("postSuccessfulWrite must not be called after IOException", rosFail.postSuccessCalled);
        Mockito.verify(rcFail, Mockito.never()).attemptRecovery(Mockito.any());

        // --------------------------------------------------------------------
        // 3. Write while the stream is presumed to be in error and recovery is allowed
        // --------------------------------------------------------------------
        ByteArrayOutputStream baosError = new ByteArrayOutputStream();
        RecoveryCoordinator rcError = Mockito.mock(RecoveryCoordinator.class);
        // make the coordinator say it is NOT too soon to recover
        Mockito.when(rcError.isTooSoon()).thenReturn(false);

        TestResilientOutputStream rosError = new TestResilientOutputStream(baosError, rcError);
        rosError.presumedInError = true; // simulate error state

        rosError.write(data, 0, data.length);

        // No bytes should have been written because we are in error state
        assertEquals("No data should be written while in error state", 0, baosError.size());
        // Recovery should have been attempted
        Mockito.verify(rcError, Mockito.times(1)).attemptRecovery(Mockito.any());
        // Neither post‑write nor post‑failure hooks should be called
        assertFalse("postSuccessfulWrite must not be called while in error state", rosError.postSuccessCalled);
        assertFalse("postIOFailure must not be called while in error state", rosError.postFailureCalled);
    }
}
