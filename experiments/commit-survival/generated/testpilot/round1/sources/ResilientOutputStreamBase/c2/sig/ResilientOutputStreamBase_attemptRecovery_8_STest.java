// Use this package and copy the imports your test needs.
package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Tests the {@code attemptRecovery()} method of {@link ResilientOutputStreamBase}.
 * The test uses a concrete subclass that simulates a failure on the first
 * {@code openFile()} call and a successful open on the second call.  The
 * {@link StatusManager} is mocked so that we can verify the exact status objects
 * that are reported.
 */
public class ResilientOutputStreamBase_attemptRecovery_8_STest {

    @Test
    public void testAttemptRecovery() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – mock Context and StatusManager
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // --------------------------------------------------------------------
        // Arrange – concrete test instance
        // --------------------------------------------------------------------
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();
        ros.setContext(mockContext);
        // allow immediate retry and only one retry attempt
        ros.setRetryParameters(1, 0L);

        // --------------------------------------------------------------------
        // Act – first recovery attempt (expected to fail)
        // --------------------------------------------------------------------
        ros.attemptRecovery();

        // --------------------------------------------------------------------
        // Assert – an ErrorStatus should have been added
        // --------------------------------------------------------------------
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).addStatus(statusCaptor.capture());
        Status firstStatus = statusCaptor.getValue();
        assertThat(firstStatus, Matchers.instanceOf(ErrorStatus.class));
        assertThat(firstStatus.getMessage(), Matchers.containsString("failed to open"));

        // --------------------------------------------------------------------
        // Reset mock to capture the second status
        // --------------------------------------------------------------------
        Mockito.reset(mockStatusManager);

        // --------------------------------------------------------------------
        // Act – second recovery attempt (expected to succeed)
        // --------------------------------------------------------------------
        ros.attemptRecovery();

        // --------------------------------------------------------------------
        // Assert – an InfoStatus should have been added
        // --------------------------------------------------------------------
        Mockito.verify(mockStatusManager).addStatus(statusCaptor.capture());
        Status secondStatus = statusCaptor.getValue();
        assertThat(secondStatus, Matchers.instanceOf(InfoStatus.class));
        assertThat(secondStatus.getMessage(), Matchers.containsString("recovered"));
    }

    /**
     * Minimal concrete subclass of {@link ResilientOutputStreamBase} that
     * simulates a failure on the first call to {@code openFile()} and a
     * successful open on subsequent calls.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {
        private int openCalls = 0;

        @Override
        protected void openFile() throws IOException {
            openCalls++;
            if (openCalls == 1) {
                // Simulate the first failure
                throw new IOException("simulated first failure");
            }
            // Subsequent calls succeed – provide a dummy output stream
            this.outputStream = new ByteArrayOutputStream();
        }

        /** Helper to set the retry configuration used by {@code attemptRecovery()}. */
        void setRetryParameters(int maxRetries, long retryPeriod) {
            this.maxRetries = maxRetries;
            this.retryPeriod = retryPeriod;
        }
    }
}
