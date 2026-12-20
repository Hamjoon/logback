package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Tests for {@link ResilientOutputStreamBase#attemptRecovery()}.
 */
public class ResilientOutputStreamBase_attemptRecovery_8_STest {

    /**
     * Concrete subclass that lets us control whether {@code openFile()} succeeds or fails.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        private boolean succeed;

        TestResilientOutputStream(boolean succeed) {
            this.succeed = succeed;
        }

        void setSucceed(boolean succeed) {
            this.succeed = succeed;
        }

        @Override
        protected void openFile() throws IOException {
            if (succeed) {
                // simulate a successful open
                this.outputStream = new ByteArrayOutputStream();
            } else {
                // simulate a failure
                throw new IOException("simulated failure");
            }
        }

        @Override
        protected void closeOutputStream() {
            // no‑op for the test
        }

        int getRetryCount() {
            return this.retryCount;
        }
    }

    @Test
    public void testAttemptRecovery() throws Exception {
        // -------------------------------------------------
        // Arrange – mocks for Context and StatusManager
        // -------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // -------------------------------------------------
        // First attempt – forced failure
        // -------------------------------------------------
        TestResilientOutputStream ros = new TestResilientOutputStream(false);
        ros.setContext(mockContext);

        ros.attemptRecovery();

        // Verify that an ErrorStatus was added
        Mockito.verify(mockStatusManager).addStatus(Mockito.argThat(
                status -> status instanceof ErrorStatus && status.getMessage() != null
        ));
        // retryCount should have been incremented
        assertEquals(1, ros.getRetryCount());

        // -------------------------------------------------
        // Second attempt – forced success
        // -------------------------------------------------
        Mockito.reset(mockStatusManager);          // clear previous interactions
        ros.setSucceed(true);                      // now openFile() will succeed

        ros.attemptRecovery();

        // Verify that an InfoStatus was added
        Mockito.verify(mockStatusManager).addStatus(Mockito.argThat(
                status -> status instanceof InfoStatus && status.getMessage() != null
        ));
        // retryCount should have been reset to zero after a successful recovery
        assertEquals(0, ros.getRetryCount());
    }
}
