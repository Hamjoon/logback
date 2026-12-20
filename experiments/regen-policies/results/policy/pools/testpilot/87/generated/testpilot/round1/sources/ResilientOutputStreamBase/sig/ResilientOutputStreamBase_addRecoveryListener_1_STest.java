package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link ResilientOutputStreamBase#addRecoveryListener(RecoveryListener)}.
 */
public class ResilientOutputStreamBase_addRecoveryListener_1_STest {

    /**
     * Verifies that a listener added via {@code addRecoveryListener} is invoked when the
     * {@code fireOnOpen()} protected method is triggered.
     */
    @Test
    public void testAddRecoveryListener() throws Exception {
        // Create a mock RecoveryListener
        RecoveryListener mockListener = Mockito.mock(RecoveryListener.class);

        // Instantiate a concrete test subclass of ResilientOutputStreamBase
        TestResilientOutputStream ros = new TestResilientOutputStream();

        // Register the mock listener
        ros.addRecoveryListener(mockListener);

        // Trigger the protected fireOnOpen() via a public wrapper in the test subclass
        ros.triggerFireOnOpen();

        // Verify that the listener's onOpen() method was called exactly once
        verify(mockListener, times(1)).onOpen();

        // Also verify that no other callbacks were invoked
        verify(mockListener, times(0)).onClose();
        verify(mockListener, times(0)).onError(Mockito.any(IOException.class));
    }

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     * exposing the protected fire methods for testing.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        private final OutputStream dummy = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                // no‑op
            }
        };

        @Override
        protected void openOutputStream() throws IOException {
            // no‑op – we don't actually open anything in the test
        }

        @Override
        protected void closeOutputStream() throws IOException {
            // no‑op – we don't actually close anything in the test
        }

        @Override
        public void write(int b) throws IOException {
            dummy.write(b);
        }

        @Override
        public void write(byte[] b) throws IOException {
            dummy.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            dummy.write(b, off, len);
        }

        // Expose the protected fireOnOpen() for the test
        void triggerFireOnOpen() {
            fireOnOpen();
        }

        // The following methods are required by the abstract base class but are not
        // needed for this particular test. They simply delegate to the dummy stream.
        @Override
        public void flush() throws IOException {
            dummy.flush();
        }

        @Override
        public void close() throws IOException {
            dummy.close();
        }

        // Provide dummy Context and StatusManager to satisfy the base class contract.
        @Override
        public void setContext(Context context) {
            super.setContext(context);
        }

        @Override
        public Context getContext() {
            return super.getContext();
        }

        @Override
        public void setStatusManager(StatusManager statusManager) {
            super.setStatusManager(statusManager);
        }

        @Override
        public StatusManager getStatusManager() {
            return super.getStatusManager();
        }
    }
}
