package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;

/**
 * Tests the {@link ResilientOutputStreamBase#write(byte[], int, int)} method.
 */
public class ResilientOutputStreamBase_write_3_STest {

    @Test
    public void testWrite() throws Exception {
        // ------------------------------------------------------------
        // Arrange – mock the Logback context and its StatusManager
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ------------------------------------------------------------
        // Arrange – mock an OutputStream that throws IOException on write
        // ------------------------------------------------------------
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom"))
               .when(mockOut)
               .write(any(byte[].class), anyInt(), anyInt());

        // ------------------------------------------------------------
        // Create a concrete instance of the abstract ResilientOutputStreamBase
        // ------------------------------------------------------------
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            protected void openFile() throws IOException {
                // No‑op for the test
            }

            @Override
            protected void closeOutputStream() throws IOException {
                // No‑op for the test
            }

            @Override
            public String getDescription() {
                return "test-output-stream";
            }
        };

        // Initialise the Context (which also wires the StatusManager)
        ros.setContext(mockContext);
        // Inject the failing OutputStream
        ros.outputStream = mockOut;

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        byte[] payload = new byte[] {1, 2, 3, 4, 5};
        ros.write(payload, 0, payload.length);

        // ------------------------------------------------------------
        // Assert – an ErrorStatus must have been added to the StatusManager
        // ------------------------------------------------------------
        Mockito.verify(mockStatusManager).add(Mockito.argThat(status -> {
            if (!(status instanceof ErrorStatus)) {
                return false;
            }
            ErrorStatus es = (ErrorStatus) status;
            // The message should mention a failure to write and contain the cause
            return es.getMessage() != null
                    && es.getMessage().toLowerCase().contains("write")
                    && es.getThrowable() instanceof IOException;
        }));
    }
}
