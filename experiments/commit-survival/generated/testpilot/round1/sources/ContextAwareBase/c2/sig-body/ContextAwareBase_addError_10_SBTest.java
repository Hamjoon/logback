package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareBase_addError_10_SBTest {

    // Simple concrete subclass of ContextAwareBase so we can instantiate it.
    private static class TestContextAware extends ContextAwareBase {
        // No extra behaviour needed.
    }

    @Test
    public void testAddError() {
        // Arrange: mock Context and its StatusManager.
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the object under test and inject the mocked context.
        TestContextAware ca = new TestContextAware();
        ca.setContext(mockContext);

        // Act: invoke the method under test.
        String testMessage = "boom";
        ca.addError(testMessage);

        // Assert: verify that an ErrorStatus was added to the StatusManager.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", captured instanceof ErrorStatus);
        assertEquals("Message should match the one passed to addError", testMessage, captured.getMessage());
        assertSame("Origin of the status should be the ContextAwareBase instance", ca, captured.getOrigin());
    }
}
