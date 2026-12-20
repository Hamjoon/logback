package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;

/**
 * Fixed version of the test that verifies the behaviour of
 * {@link ResilientOutputStreamBase#write(byte[], int, int)}.
 *
 * The original test failed because the concrete subclass did not implement the
 * abstract {@code openNewOutputStream()} method, accessed private fields
 * directly, and used methods that are not part of the public API of
 * {@code ResilientOutputStreamBase}.  This version:
 *
 * <ul>
 *   <li>Provides the required abstract method implementation.</li>
 *   <li>Uses reflection to set the private {@code recoveryCoordinator} and
 *       {@code presumedInError} fields.</li>
 *   <li>Overrides {@code attemptRecovery()} so that the test can verify that it
 *       has been invoked.</li>
 *   <li>Disambiguates the {@code StatusManager.add(...)} call.</li>
 * </ul>
 */
public class ResilientOutputStreamBase_write_3_SBTest {

    /**
     * Concrete subclass that makes {@link ResilientOutputStreamBase} instantiable
     * and gives us hooks for the verification performed in the test.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        /** flag used to check whether {@code attemptRecovery()} was called */
        private boolean attemptRecoveryCalled = false;

        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // Not needed for the tests – the underlying stream is injected via reflection.
            return null;
        }

        @Override
        protected void closeOutputStream() throws IOException {
            // No‑op – the real close logic is irrelevant for the unit test.
        }

        @Override
        public String getFileName() {
            return "testFile";
        }

        @Override
        public String getDescription() {
            return "test description";
        }

        @Override
        protected void attemptRecovery() {
            attemptRecoveryCalled = true;
        }

        /** expose the flag for assertions */
        boolean wasAttemptRecoveryCalled() {
            return attemptRecoveryCalled;
        }

        /** helper to set the private {@code presumedInError} flag */
        void setPresumedInError(boolean value) {
            try {
                java.lang.reflect.Field f = ResilientOutputStreamBase.class
                        .getDeclaredField("presumedInError");
                f.setAccessible(true);
                f.set(this, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** helper to inject a mock {@code RecoveryCoordinator} */
        void setRecoveryCoordinator(Object rc) {
            try {
                java.lang.reflect.Field f = ResilientOutputStreamBase.class
                        .getDeclaredField("recoveryCoordinator");
                f.setAccessible(true);
                f.set(this, rc);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** helper to inject a mock {@code OutputStream} */
        void setOutputStream(OutputStream os) {
            try {
                java.lang.reflect.Field f = ResilientOutputStreamBase.class
                        .getDeclaredField("os");
                f.setAccessible(true);
                f.set(this, os);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testWrite() throws Exception {
        // -----------------------------------------------------------------
        // Common test fixtures
        // -----------------------------------------------------------------
        TestResilientOutputStreamBase ros = Mockito.spy(new TestResilientOutputStreamBase());

        // mock the underlying OutputStream
        OutputStream osMock = Mockito.mock(OutputStream.class);
        ros.setOutputStream(osMock); // inject via reflection

        // mock the recovery coordinator (inner class of ResilientOutputStreamBase)
        Class<?> rcClass = Class.forName(
                "ch.qos.logback.core.recovery.ResilientOutputStreamBase$RecoveryCoordinator");
        Object rcMock = Mockito.mock(rcClass);
        ros.setRecoveryCoordinator(rcMock);

        // mock context / status manager (used by postIOFailure)
        Context ctxMock = Mockito.mock(Context.class);
        StatusManager smMock = Mockito.mock(StatusManager.class);
        Mockito.when(ctxMock.getStatusManager()).thenReturn(smMock);
        ros.setContext(ctxMock);

        byte[] data = new byte[]{10, 20, 30, 40};

        // -----------------------------------------------------------------
        // 1. Normal write – successful path
        // -----------------------------------------------------------------
        ros.setPresumedInError(false); // not in error
        ros.write(data, 1, 2); // should write bytes 20,30

        Mockito.verify(osMock).write(data, 1, 2);
        // no exception → no recovery, no status added
        Mockito.verifyNoInteractions(smMock);

        // reset interactions for the next scenario
        Mockito.reset(osMock, smMock, rcMock);

        // -----------------------------------------------------------------
        // 2. IOException during write – error handling path
        // -----------------------------------------------------------------
        ros.setPresumedInError(false);
        IOException ioEx = new IOException("simulated write failure");
        Mockito.doThrow(ioEx).when(osMock).write(any(byte[].class), anyInt(), anyInt());

        ros.write(data, 0, 3); // attempt to write first three bytes

        Mockito.verify(osMock).write(data, 0, 3);
        // an ErrorStatus containing the exception must be added to the manager
        Mockito.verify(smMock).add(Mockito.argThat((Status status) ->
                status instanceof ErrorStatus && ((ErrorStatus) status).getThrowable() == ioEx));

        // reset for the next scenario
        Mockito.reset(osMock, smMock, rcMock);

        // -----------------------------------------------------------------
        // 3. Presumed error – recovery is allowed (isTooSoon == false)
        // -----------------------------------------------------------------
        ros.setPresumedInError(true); // stream is in error
        Mockito.when(rcMock.getClass()
                .getMethod("isTooSoon")
                .invoke(rcMock))
                .thenReturn(false); // not too soon for recovery

        // Because the method is invoked via reflection inside the class, we need to
        // stub it on the mock directly:
        Mockito.when(((ResilientOutputStreamBase.RecoveryCoordinator) rcMock).isTooSoon())
                .thenReturn(false);

        ros.write(data, 0, 1); // invoke write; should trigger recovery attempt

        Mockito.verify(((ResilientOutputStreamBase.RecoveryCoordinator) rcMock)).isTooSoon();
        assertTrue("attemptRecovery() should have been called", ros.wasAttemptRecoveryCalled());
        Mockito.verifyNoInteractions(osMock); // underlying stream must not be used

        // reset for the final scenario
        Mockito.reset(osMock, smMock, rcMock);
        ros = Mockito.spy(new TestResilientOutputStreamBase());
        ros.setOutputStream(osMock);
        ros.setRecoveryCoordinator(rcMock);
        ros.setContext(ctxMock);

        // -----------------------------------------------------------------
        // 4. Presumed error – recovery is suppressed (isTooSoon == true)
        // -----------------------------------------------------------------
        ros.setPresumedInError(true);
        Mockito.when(((ResilientOutputStreamBase.RecoveryCoordinator) rcMock).isTooSoon())
                .thenReturn(true); // too soon for recovery

        ros.write(data, 0, 1); // invoke write; should *not* attempt recovery

        Mockito.verify(((ResilientOutputStreamBase.RecoveryCoordinator) rcMock)).isTooSoon();
        assertFalse("attemptRecovery() must NOT have been called", ros.wasAttemptRecoveryCalled());
        Mockito.verifyNoInteractions(osMock);
    }
}
