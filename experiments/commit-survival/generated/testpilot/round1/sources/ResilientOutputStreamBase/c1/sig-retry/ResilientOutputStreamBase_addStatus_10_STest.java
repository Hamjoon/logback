package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

/**
 * Tests for {@link ResilientOutputStreamBase#addStatus(Status)}.
 */
public class ResilientOutputStreamBase_addStatus_10_STest {

    /**
     * Minimal concrete implementation of {@link ResilientOutputStreamBase}
     * required for instantiation in the test.
     */
    private static class DummyResilientOutputStream extends ResilientOutputStreamBase {

        /** expose a way to set the {@link StatusManager} for the test */
        public void setStatusManager(StatusManager sm) {
            // {@code statusManager} is a protected field in ResilientOutputStreamBase
            this.statusManager = sm;
        }

        @Override
        protected void openFile() {
            // No‑op for test
        }

        @Override
        protected OutputStream openNewOutputStream() {
            // Return a harmless stream – it will never be used in this test
            return new ByteArrayOutputStream();
        }

        @Override
        public void write(int b) {
            // No‑op for test
        }

        @Override
        public void write(byte[] b) {
            // No‑op for test
        }

        @Override
        public void write(byte[] b, int off, int len) {
            // No‑op for test
        }

        @Override
        public void close() {
            // No‑op for test
        }
    }

    @Test
    public void testAddStatus() {
        // Arrange: create a mock StatusManager and a concrete ResilientOutputStreamBase instance
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        DummyResilientOutputStream ros = new DummyResilientOutputStream();

        // Act & Assert 1: when a StatusManager is present, addStatus must delegate to it
        ros.setStatusManager(mockManager);
        Status errorStatus = new ErrorStatus("test error", ros);
        ros.addStatus(errorStatus);
        Mockito.verify(mockManager, Mockito.times(1)).add(errorStatus);

        // Act & Assert 2: when the StatusManager is null, addStatus must not throw
        ros.setStatusManager(null);
        // No exception should be thrown for any status type
        ros.addStatus(new InfoStatus("info message", ros));
    }
}
