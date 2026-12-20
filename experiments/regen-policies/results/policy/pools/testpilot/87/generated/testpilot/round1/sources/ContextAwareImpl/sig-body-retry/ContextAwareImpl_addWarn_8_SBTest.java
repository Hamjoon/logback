package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_addWarn_8_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Origin object that will be stored inside ContextAwareImpl
        Object origin = new Object();

        // Create the object under test using the constructor that requires Context and origin
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, origin);

        String warningMessage = "test warning";

        // Act: invoke the method under test
        impl.addWarn(warningMessage);

        // Assert: verify that a WarnStatus was added with correct message and origin
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        assertEquals("Message should match the one passed to addWarn",
                warningMessage, capturedStatus.getMessage());
        assertSame("Origin should be the object supplied to the ContextAwareImpl constructor",
                origin, capturedStatus.getOrigin());
    }
}
