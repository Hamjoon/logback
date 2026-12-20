package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Tests for {@link ResilientOutputStreamBase#attemptRecovery()}.
 */
public class ResilientOutputStreamBase_attemptRecovery_8_STest {

    /**
     * Concrete subclass that lets us control whether {@code openNewOutputStream()} succeeds or fails.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        private boolean succeed;

        TestResilientOutputStream(boolean succeed) {
            this.succeed = succeed;
        }

        void setSucceed(boolean succeed) {
            this.succeed = succeed;
        }

        /**
         * The base class calls this method when it wants to (re)open the underlying stream.
         * We either return a fresh {@link ByteArrayOutputStream} (success) or throw an {@link IOException}
         * (failure) depending on the {@code succeed} flag.
         */
        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            if (succeed) {
                return new ByteArrayOutputStream();
            } else {
                throw new IOException("simulated failure");
            }
        }

        /**
         * No‑op – the test does not need any special clean‑up.
         */
        @Override
        protected void closeOutputStream() {
            // nothing to do for the test
        }

        /**
         * Expose the current retry count for assertions.
         */
        int getRetryCount() {
            // {@code retryCount} is {@code protected} in older Logback versions and {@code private}
            // in newer ones.  Using reflection makes the test work against both.
            try {
                java.lang.reflect.Field f = ResilientOutputStreamBase.class.getDeclaredField("retryCount");
                f.setAccessible(true);
                return f.getInt(this);
            } catch (Exception e) {
                throw new AssertionError("Unable to read retryCount", e);
            }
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
        Mockito.verify(mockStatusManager).add(Mockito.argThat(
                (Status status) -> status instanceof ErrorStatus && status.getMessage() != null
        ));
        // retryCount should have been incremented
        assertEquals(1, ros.getRetryCount());

        // -------------------------------------------------
        // Second attempt – forced success
        // -------------------------------------------------
        Mockito.reset(mockStatusManager);          // clear previous interactions
        ros.setSucceed(true);                      // now openNewOutputStream() will succeed

        ros.attemptRecovery();

        // Verify that an InfoStatus was added
        Mockito.verify(mockStatusManager).add(Mockito.argThat(
                (Status status) -> status instanceof InfoStatus && status.getMessage() != null
        ));
        // retryCount should have been reset to zero after a successful recovery
        assertEquals(0, ros.getRetryCount());
    }
}
