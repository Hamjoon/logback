package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.argThat;

/**
 * Tests the {@link ResilientOutputStreamBase#attemptRecovery()} method.
 */
public class ResilientOutputStreamBase_attemptRecovery_8_STest {

    /**
     * Concrete subclass that simulates a failure on the first call to {@code openFile()}
     * and a successful opening on the second call.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        private int openCalls = 0;

        @Override
        protected void openFile() throws IOException {
            openCalls++;
            if (openCalls == 1) {
                // Simulate the first attempt failing
                throw new IOException("simulated first‑call failure");
            } else {
                // Second attempt succeeds – install a dummy output stream
                this.outputStream = new ByteArrayOutputStream();
            }
        }

        // The abstract write/flush/close methods are not used in this test
        @Override
        public void write(int b) throws IOException { /* no‑op */ }

        @Override
        public void flush() throws IOException { /* no‑op */ }

        @Override
        public void close() throws IOException { /* no‑op */ }
    }

    @Test
    public void testAttemptRecovery() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – mock Context and StatusManager so we can capture status events
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        TestResilientOutputStream ros = new TestResilientOutputStream();
        ros.setContext(mockContext);
        // The filename is only used for status messages; any non‑null value works.
        ros.setFile("dummy.log");
        // Disable any back‑off delay so the second call runs immediately.
        ros.setRetryPeriod(0L);

        // --------------------------------------------------------------------
        // Act – first recovery attempt (expected to fail)
        // --------------------------------------------------------------------
        ros.attemptRecovery();

        // --------------------------------------------------------------------
        // Assert – an ErrorStatus should have been added to the manager
        // --------------------------------------------------------------------
        Mockito.verify(mockStatusManager).add(argThat(status ->
                status instanceof ErrorStatus &&
                ((ErrorStatus) status).getMessage().contains("Failed"))
        );

        // --------------------------------------------------------------------
        // Act – second recovery attempt (expected to succeed)
        // --------------------------------------------------------------------
        ros.attemptRecovery();

        // --------------------------------------------------------------------
        // Assert – an InfoStatus should have been added to the manager
        // --------------------------------------------------------------------
        Mockito.verify(mockStatusManager).add(argThat(status ->
                status instanceof InfoStatus &&
                ((InfoStatus) status).getMessage().contains("Successfully"))
        );

        // --------------------------------------------------------------------
        // Additional sanity check – the internal outputStream should now be set
        // --------------------------------------------------------------------
        Field outField = ResilientOutputStreamBase.class.getDeclaredField("outputStream");
        outField.setAccessible(true);
        Object out = outField.get(ros);
        assertNotNull("outputStream should be non‑null after successful recovery", out);
    }
}
