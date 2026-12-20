package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_addStatus_10_STest {

    @Test
    public void testAddStatus() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract class, providing a stub for the
        // abstract openNewOutputStream() method.
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            public void write(int b) {
                // no‑op for testing
            }

            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                // Return a harmless in‑memory stream; the actual content is irrelevant for this test.
                return new ByteArrayOutputStream();
            }
        };
        ros.setContext(mockContext);

        // Create a status to add
        Status status = new InfoStatus("test info", ros);

        // Act: add the status
        ros.addStatus(status);

        // Assert: the status manager received the status exactly once
        verify(mockStatusManager, times(1)).add(status);
    }
}
