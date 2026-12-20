package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_addStatus_10_STest {

    @Test
    public void testAddStatus() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract class
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            public void write(int b) {
                // no‑op for testing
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
