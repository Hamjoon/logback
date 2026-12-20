package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareBase_addError_10_STest {

    @Test
    public void testAddError() {
        // Arrange: create a ContextAwareBase instance and mock collaborators
        ContextAwareBase aware = new ContextAwareBase();
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        aware.setContext(mockContext);

        // Act: invoke the method under test
        String testMessage = "Something went wrong";
        aware.addError(testMessage);

        // Assert: verify that an ErrorStatus was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", captured instanceof ErrorStatus);
        assertEquals("Message should match the one passed to addError", testMessage, captured.getMessage());
        assertSame("Origin of the status should be the ContextAwareBase instance", aware, captured.getOrigin());
    }
}
