package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

/**
 * Tests for {@link ResilientOutputStreamBase#addStatus(Status)}.
 */
public class ResilientOutputStreamBase_addStatus_10_STest {

    @Test
    public void testAddStatus() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract class
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            public void write(int b) {
                // no‑op for testing
            }

            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                // Return a harmless in‑memory stream for the test
                return new ByteArrayOutputStream();
            }
        };
        ros.setContext(mockContext);

        // Create a status to add
        Status status = new InfoStatus("test info status", ros);

        // Act: invoke the method under test
        ros.addStatus(status);

        // Assert: the status should be delegated to the StatusManager exactly once
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(status);
    }
}
