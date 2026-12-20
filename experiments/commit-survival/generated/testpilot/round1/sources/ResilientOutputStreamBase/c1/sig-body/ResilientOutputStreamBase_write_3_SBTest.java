package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;

/**
 * Tests the {@link ResilientOutputStreamBase#write(byte[], int, int)} method.
 * The test covers the normal write path, the IOException handling path,
 * and the error‑recovery logic when the stream is presumed to be in error.
 */
public class ResilientOutputStreamBase_write_3_SBTest {

    /**
     * Concrete subclass that makes {@link ResilientOutputStreamBase} instantiable.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {
        @Override
        protected void openFile() throws IOException {
            // no‑op for testing
        }

        @Override
        protected void closeFile() throws IOException {
            // no‑op for testing
        }

        @Override
        public String getFileName() {
            return "testFile";
        }

        @Override
        public String getDescription() {
            return "test description";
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
        ros.os = osMock; // protected field, same package access

        // mock the recovery coordinator
        ResilientOutputStreamBase.RecoveryCoordinator rcMock =
                Mockito.mock(ResilientOutputStreamBase.RecoveryCoordinator.class);
        ros.recoveryCoordinator = rcMock;

        // mock context / status manager (used by postIOFailure)
        Context ctxMock = Mockito.mock(Context.class);
        StatusManager smMock = Mockito.mock(StatusManager.class);
        Mockito.when(ctxMock.getStatusManager()).thenReturn(smMock);
        ros.setContext(ctxMock);

        byte[] data = new byte[]{10, 20, 30, 40};

        // -----------------------------------------------------------------
        // 1. Normal write – successful path
        // -----------------------------------------------------------------
        Mockito.doReturn(false).when(ros).isPresumedInError(); // not in error
        ros.write(data, 1, 2); // should write bytes 20,30

        Mockito.verify(osMock).write(data, 1, 2);
        Mockito.verify(ros).postSuccessfulWrite();

        // reset interactions for the next scenario
        Mockito.reset(osMock, ros, rcMock, smMock);

        // -----------------------------------------------------------------
        // 2. IOException during write – error handling path
        // -----------------------------------------------------------------
        Mockito.doReturn(false).when(ros).isPresumedInError(); // still not in error
        IOException ioEx = new IOException("simulated write failure");
        Mockito.doThrow(ioEx).when(osMock).write(any(byte[].class), anyInt(), anyInt());

        ros.write(data, 0, 3); // attempt to write first three bytes

        Mockito.verify(osMock).write(data, 0, 3);
        Mockito.verify(ros).postIOFailure(ioEx);
        // verify that an ErrorStatus containing the exception was added
        Mockito.verify(smMock).add(Mockito.argThat(
                status -> status instanceof ErrorStatus && ((ErrorStatus) status).getThrowable() == ioEx));

        // reset for the next scenario
        Mockito.reset(osMock, ros, rcMock, smMock);

        // -----------------------------------------------------------------
        // 3. Presumed error – recovery is allowed (isTooSoon == false)
        // -----------------------------------------------------------------
        Mockito.doReturn(true).when(ros).isPresumedInError(); // stream is in error
        Mockito.when(rcMock.isTooSoon()).thenReturn(false);   // not too soon for recovery

        ros.write(data, 0, 1); // invoke write; should trigger recovery attempt

        Mockito.verify(rcMock).isTooSoon();
        Mockito.verify(ros).attemptRecovery();
        Mockito.verifyNoInteractions(osMock); // underlying stream must not be used

        // reset for the final scenario
        Mockito.reset(osMock, ros, rcMock, smMock);

        // -----------------------------------------------------------------
        // 4. Presumed error – recovery is suppressed (isTooSoon == true)
        // -----------------------------------------------------------------
        Mockito.doReturn(true).when(ros).isPresumedInError(); // still in error
        Mockito.when(rcMock.isTooSoon()).thenReturn(true);    // too soon for recovery

        ros.write(data, 0, 1); // invoke write; should *not* attempt recovery

        Mockito.verify(rcMock).isTooSoon();
        Mockito.verify(ros, Mockito.never()).attemptRecovery();
        Mockito.verifyNoInteractions(osMock);
    }
}
