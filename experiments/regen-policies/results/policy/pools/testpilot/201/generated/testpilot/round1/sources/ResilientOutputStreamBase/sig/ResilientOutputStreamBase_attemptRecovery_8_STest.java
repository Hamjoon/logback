package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_attemptRecovery_8_STest {

    /**
     * A minimal concrete implementation of {@link ResilientOutputStreamBase}
     * that allows us to control the behaviour of {@code openFile()}.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        private final OutputStream successfulStream = new ByteArrayOutputStream();
        private int invocationCount = 0; // counts how many times openFile() is called

        @Override
        protected OutputStream openFile() throws IOException {
            // First call fails, subsequent calls succeed
            if (invocationCount++ == 0) {
                throw new IOException("simulated first‑time failure");
            }
            return successfulStream;
        }

        // expose the protected fields for assertions
        int getRetryCount() {
            return retryCount;
        }

        OutputStream getCurrentStream() {
            return outputStream;
        }
    }

    @Test
    public void testAttemptRecovery() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – mock the Logback context and its StatusManager
        // --------------------------------------------------------------------
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // --------------------------------------------------------------------
        // Arrange – create the concrete ResilientOutputStreamBase instance
        // --------------------------------------------------------------------
        TestResilientOutputStream ros = new TestResilientOutputStream();
        ros.setContext(mockContext);
        // make the retry logic immediate so we do not have to wait
        ros.setMaxRetries(2);
        ros.setRetryPeriod(0L);

        // --------------------------------------------------------------------
        // Act – first recovery attempt (expected to fail)
        // --------------------------------------------------------------------
        ros.attemptRecovery();

        // --------------------------------------------------------------------
        // Assert – after the failure
        // --------------------------------------------------------------------
        // 1. retryCount should have been incremented
        assertThat(ros.getRetryCount(), is(1));

        // 2. an ErrorStatus must have been added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status firstStatus = statusCaptor.getValue();
        assertThat(firstStatus, instanceOf(ErrorStatus.class));
        assertThat(firstStatus.getMessage(), containsString("simulated first-time failure"));

        // --------------------------------------------------------------------
        // Act – second recovery attempt (expected to succeed)
        // --------------------------------------------------------------------
        ros.attemptRecovery();

        // --------------------------------------------------------------------
        // Assert – after the success
        // --------------------------------------------------------------------
        // 1. retryCount must be reset to 0
        assertThat(ros.getRetryCount(), is(0));

        // 2. the output stream must be the successful one
        assertNotNull(ros.getCurrentStream());
        assertSame(ros.successfulStream, ros.getCurrentStream());

        // 3. an InfoStatus must have been added (second call to add)
        verify(mockStatusManager, times(2)).add(statusCaptor.capture());
        Status secondStatus = statusCaptor.getAllValues().get(1);
        assertThat(secondStatus, instanceOf(InfoStatus.class));
        assertThat(secondStatus.getMessage(), containsString("recovered"));
    }
}
