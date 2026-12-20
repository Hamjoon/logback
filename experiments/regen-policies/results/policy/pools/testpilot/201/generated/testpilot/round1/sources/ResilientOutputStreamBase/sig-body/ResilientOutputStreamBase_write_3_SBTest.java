package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Tests for {@link ResilientOutputStreamBase#write(byte[], int, int)}.
 * The test covers the four logical branches inside the method:
 * <ul>
 *   <li>presumed error &amp; recovery not too soon → {@code attemptRecovery} is invoked</li>
 *   <li>presumed error &amp; recovery too soon → nothing is done</li>
 *   <li>no error &amp; write succeeds → {@code postSuccessfulWrite} is invoked</li>
 *   <li>no error &amp; write throws {@link IOException} → {@code postIOFailure} is invoked</li>
 * </ul>
 */
public class ResilientOutputStreamBase_write_3_SBTest {

    /**
     * Concrete test subclass exposing the protected hooks of {@link ResilientOutputStreamBase}.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        // flags inspected by the test
        boolean presumedInError;
        boolean successfulWriteCalled;
        boolean ioFailureCalled;
        IOException ioFailureException;
        boolean attemptRecoveryCalled;

        TestResilientOutputStream(OutputStream os,
                                  ResilientOutputStreamBase.RecoveryCoordinator rc) {
            this.os = os;                     // protected field in the base class
            this.recoveryCoordinator = rc;   // protected field in the base class
        }

        @Override
        protected boolean isPresumedInError() {
            return presumedInError;
        }

        @Override
        protected void postSuccessfulWrite() {
            successfulWriteCalled = true;
        }

        @Override
        protected void postIOFailure(IOException e) {
            ioFailureCalled = true;
            ioFailureException = e;
        }

        @Override
        protected void attemptRecovery() {
            attemptRecoveryCalled = true;
        }
    }

    @Test
    public void testWrite() throws Exception {
        byte[] data = "hello".getBytes();

        // --------------------------------------------------------------------
        // 1. Presumed error, recovery not too soon → attemptRecovery() is called
        // --------------------------------------------------------------------
        OutputStream mockOs1 = Mockito.mock(OutputStream.class);
        ResilientOutputStreamBase.RecoveryCoordinator mockRc1 =
                Mockito.mock(ResilientOutputStreamBase.RecoveryCoordinator.class);
        Mockito.when(mockRc1.isTooSoon()).thenReturn(false);

        TestResilientOutputStream ros1 = new TestResilientOutputStream(mockOs1, mockRc1);
        ros1.presumedInError = true;

        ros1.write(data, 0, data.length);

        assertTrue("attemptRecovery should have been invoked", ros1.attemptRecoveryCalled);
        Mockito.verify(mockOs1, Mockito.never())
                .write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        // --------------------------------------------------------------------
        // 2. Presumed error, recovery too soon → nothing happens
        // --------------------------------------------------------------------
        ros1.attemptRecoveryCalled = false; // reset flag
        Mockito.when(mockRc1.isTooSoon()).thenReturn(true);

        ros1.write(data, 0, data.length);

        assertFalse("attemptRecovery must NOT be invoked when recovery is too soon",
                ros1.attemptRecoveryCalled);
        Mockito.verify(mockOs1, Mockito.never())
                .write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        // --------------------------------------------------------------------
        // 3. No error, write succeeds → postSuccessfulWrite() is called
        // --------------------------------------------------------------------
        OutputStream mockOs2 = Mockito.mock(OutputStream.class);
        ResilientOutputStreamBase.RecoveryCoordinator mockRc2 =
                Mockito.mock(ResilientOutputStreamBase.RecoveryCoordinator.class);
        // isTooSoon is irrelevant when not in error, but we stub it anyway
        Mockito.when(mockRc2.isTooSoon()).thenReturn(false);

        TestResilientOutputStream ros2 = new TestResilientOutputStream(mockOs2, mockRc2);
        ros2.presumedInError = false;

        ros2.write(data, 1, data.length - 1); // write a sub‑range

        Mockito.verify(mockOs2).write(data, 1, data.length - 1);
        assertTrue("postSuccessfulWrite should have been invoked", ros2.successfulWriteCalled);
        assertFalse("attemptRecovery must NOT be invoked on successful write",
                ros2.attemptRecoveryCalled);
        assertFalse("postIOFailure must NOT be invoked on successful write",
                ros2.ioFailureCalled);

        // --------------------------------------------------------------------
        // 4. No error, write throws IOException → postIOFailure() is called
        // --------------------------------------------------------------------
        OutputStream mockOs3 = Mockito.mock(OutputStream.class);
        IOException boom = new IOException("boom");
        Mockito.doThrow(boom)
                .when(mockOs3)
                .write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        TestResilientOutputStream ros3 = new TestResilientOutputStream(mockOs3, mockRc2);
        ros3.presumedInError = false;

        ros3.write(data, 0, data.length);

        assertTrue("postIOFailure should have been invoked", ros3.ioFailureCalled);
        assertNotNull("IOException passed to postIOFailure must not be null", ros3.ioFailureException);
        assertEquals("boom", ros3.ioFailureException.getMessage());
        assertFalse("postSuccessfulWrite must NOT be invoked after failure",
                ros3.successfulWriteCalled);
        assertFalse("attemptRecovery must NOT be invoked after failure",
                ros3.attemptRecoveryCalled);
    }
}
