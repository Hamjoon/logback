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
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.argThat;

/**
 * Tests the {@link ResilientOutputStreamBase#attemptRecovery()} method.
 */
public class ResilientOutputStreamBase_attemptRecovery_8_STest {

    /**
     * Concrete subclass that simulates a failure on the first call to {@code openNewOutputStream()}
     * and a successful opening on the second call.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        private int openCalls = 0;

        /**
         * First call throws an {@link IOException}, second call returns a dummy
         * {@link ByteArrayOutputStream}.
         */
        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            openCalls++;
            if (openCalls == 1) {
                // Simulate the first attempt failing
                throw new IOException("simulated first‑call failure");
            }
            // Second attempt succeeds – return a dummy output stream
            return new ByteArrayOutputStream();
        }

        // The abstract {@link OutputStream} methods – they are not used by the test
        // but must be present to make the class concrete.
        @Override
        public void write(int b) throws IOException {
            if (outputStream == null) {
                throw new IOException("output stream not opened");
            }
            outputStream.write(b);
        }

        @Override
        public void write(byte[] b) throws IOException {
            write(b, 0, b.length);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (outputStream == null) {
                throw new IOException("output stream not opened");
            }
            outputStream.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            if (outputStream != null) {
                outputStream.flush();
            }
        }

        @Override
        public void close() throws IOException {
            if (outputStream != null) {
                outputStream.close();
            }
        }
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

        // The base class does not expose public setters for file name / retry period,
        // so we set them via reflection.
        Field fileField = ResilientOutputStreamBase.class.getDeclaredField("fileName");
        fileField.setAccessible(true);
        fileField.set(ros, "dummy.log");

        Field retryField = ResilientOutputStreamBase.class.getDeclaredField("retryPeriod");
        retryField.setAccessible(true);
        retryField.setLong(ros, 0L); // no back‑off delay

        // --------------------------------------------------------------------
        // Act – first recovery attempt (expected to fail)
        // --------------------------------------------------------------------
        ros.attemptRecovery();

        // --------------------------------------------------------------------
        // Assert – an ErrorStatus should have been added to the manager
        // --------------------------------------------------------------------
        Mockito.verify(mockStatusManager).add(argThat((Status s) ->
                s instanceof ErrorStatus &&
                ((ErrorStatus) s).getMessage().contains("Failed")
        ));

        // --------------------------------------------------------------------
        // Act – second recovery attempt (expected to succeed)
        // --------------------------------------------------------------------
        ros.attemptRecovery();

        // --------------------------------------------------------------------
        // Assert – an InfoStatus should have been added to the manager
        // --------------------------------------------------------------------
        Mockito.verify(mockStatusManager).add(argThat((Status s) ->
                s instanceof InfoStatus &&
                ((InfoStatus) s).getMessage().contains("Successfully")
        ));

        // --------------------------------------------------------------------
        // Additional sanity check – the internal outputStream should now be set
        // --------------------------------------------------------------------
        Field outField = ResilientOutputStreamBase.class.getDeclaredField("outputStream");
        outField.setAccessible(true);
        Object out = outField.get(ros);
        assertNotNull("outputStream should be non‑null after successful recovery", out);
    }
}
