package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_write_4_SBTest {

    /**
     * A minimal concrete implementation of {@link ResilientOutputStreamBase}
     * that delegates to a supplied {@link OutputStream}. The protected
     * hook methods are left empty so that they can be spied on.
     */
    static class TestResilientOutputStream extends ResilientOutputStreamBase {
        TestResilientOutputStream(OutputStream os,
                                  RecoveryCoordinator rc) {
            // initialise the underlying stream
            this.os = os;
            // the base class keeps the coordinator in a private field;
            // it provides a protected setter for it.
            setRecoveryCoordinator(rc);
        }

        @Override
        protected OutputStream openNewOutputStream() {
            // For the purpose of the test we simply return the same stream.
            return this.os;
        }

        @Override
        public void attemptRecovery() {
            // intentionally empty – spy will verify invocation
        }

        @Override
        public void postSuccessfulWrite() {
            // intentionally empty – spy will verify invocation
        }

        @Override
        public void postIOFailure(IOException e) {
            // intentionally empty – spy will verify invocation
        }

        // -----------------------------------------------------------------
        // ContextAware implementation – not needed for the tests, but must
        // be present to satisfy the abstract contract.
        // -----------------------------------------------------------------
        @Override
        public void addStatus(Status status) {}

        @Override
        public void addInfo(String msg) {}

        @Override
        public void addInfo(String msg, Throwable ex) {}

        @Override
        public void addWarn(String msg) {}

        @Override
        public void addWarn(String msg, Throwable ex) {}

        @Override
        public void addError(String msg) {}

        @Override
        public void addError(String msg, Throwable ex) {}

        @Override
        public void setContext(Context context) {}

        @Override
        public Context getContext() { return null; }

        @Override
        public void setName(String name) {}

        @Override
        public String getName() { return null; }

        @Override
        public void setStatusManager(StatusManager statusManager) {}

        @Override
        public StatusManager getStatusManager() { return null; }
    }

    @Test
    public void testWrite() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1 – normal write succeeds and postSuccessfulWrite() is called
        // -----------------------------------------------------------------
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ResilientOutputStreamBase.RecoveryCoordinator rcMock =
                mock(ResilientOutputStreamBase.RecoveryCoordinator.class);
        TestResilientOutputStream ros =
                spy(new TestResilientOutputStream(baos, rcMock));

        ros.write(65); // write 'A'

        assertEquals("Byte should have been written", 1, baos.size());
        assertEquals("Written byte must match", (byte) 65, baos.toByteArray()[0]);
        verify(ros, times(1)).postSuccessfulWrite();
        verify(ros, never()).postIOFailure(any(IOException.class));
        verify(ros, never()).attemptRecovery();

        // -----------------------------------------------------------------
        // Scenario 2 – presumed error, recovery not throttled → attemptRecovery()
        // -----------------------------------------------------------------
        reset(ros); // clear previous interactions
        ros.setPresumedInError(true);
        when(rcMock.isTooSoon()).thenReturn(false);

        ros.write(66); // should *not* write to baos

        assertEquals("No bytes should be written when in error", 0, baos.size());
        verify(ros, times(1)).attemptRecovery();
        verify(ros, never()).postSuccessfulWrite();
        verify(ros, never()).postIOFailure(any(IOException.class));

        // -----------------------------------------------------------------
        // Scenario 3 – presumed error, recovery throttled → no attemptRecovery()
        // -----------------------------------------------------------------
        reset(ros);
        ros.setPresumedInError(true);
        when(rcMock.isTooSoon()).thenReturn(true);

        ros.write(67); // again, nothing should be written

        assertEquals("No bytes should be written when recovery is throttled", 0, baos.size());
        verify(ros, never()).attemptRecovery();
        verify(ros, never()).postSuccessfulWrite();
        verify(ros, never()).postIOFailure(any(IOException.class));

        // -----------------------------------------------------------------
        // Scenario 4 – write throws IOException → postIOFailure() is invoked
        // -----------------------------------------------------------------
        OutputStream failingOs = mock(OutputStream.class);
        IOException ioException = new IOException("simulated failure");
        doThrow(ioException).when(failingOs).write(anyInt());

        TestResilientOutputStream rosFail =
                spy(new TestResilientOutputStream(failingOs, rcMock));
        rosFail.setPresumedInError(false); // ensure normal path is taken

        rosFail.write(68); // triggers the mocked exception

        verify(rosFail, times(1)).postIOFailure(ioException);
        verify(rosFail, never()).postSuccessfulWrite();
        verify(rosFail, never()).attemptRecovery();
    }
}
