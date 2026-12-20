package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests the {@link ResilientOutputStreamBase#write(byte[], int, int)} method.
 * The test verifies that when the underlying {@link OutputStream} throws an {@link IOException},
 * the stream is marked as being in error and an {@link ErrorStatus} is reported to the
 * {@link StatusManager}.
 */
public class ResilientOutputStreamBase_write_3_SBTest {

    /**
     * A minimal concrete implementation of {@link ResilientOutputStreamBase} used for testing.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        TestResilientOutputStream(OutputStream os,
                                  RecoveryCoordinator recoveryCoordinator,
                                  Context context) {
            this.os = os;
            this.recoveryCoordinator = recoveryCoordinator;
            this.context = context;
        }

        @Override
        protected void attemptRecovery() {
            // No‑op for this test
        }

        @Override
        protected void postSuccessfulWrite() {
            // No‑op for this test
        }

        @Override
        protected void postIOFailure(IOException e) {
            // Use the default implementation which marks the stream as erroneous
            // and reports an ErrorStatus.
            super.postIOFailure(e);
        }
    }

    @Test
    public void testWrite() throws Exception {
        // ----- arrange ---------------------------------------------------------
        OutputStream mockOs = Mockito.mock(OutputStream.class);
        RecoveryCoordinator mockCoordinator = Mockito.mock(RecoveryCoordinator.class);
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Simulate a failing write
        Mockito.doThrow(new IOException("boom")).when(mockOs).write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        TestResilientOutputStream ros = new TestResilientOutputStream(mockOs, mockCoordinator, mockContext);

        // ----- act -------------------------------------------------------------
        byte[] data = new byte[] { 1, 2, 3, 4 };
        ros.write(data, 0, data.length);

        // ----- assert -----------------------------------------------------------
        // The stream should now be marked as being in error.
        assertTrue("Stream should be marked as presumed in error after IOException", ros.isPresumedInError());

        // An ErrorStatus must have been added to the StatusManager.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());
        assertThat("Added status should be an ErrorStatus", statusCaptor.getValue(), instanceOf(ErrorStatus.class));
    }
}
