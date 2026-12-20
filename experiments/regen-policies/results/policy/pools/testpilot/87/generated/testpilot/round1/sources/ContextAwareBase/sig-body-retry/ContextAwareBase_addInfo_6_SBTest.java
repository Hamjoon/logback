package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareBase_addInfo_6_SBTest {

    @Test
    public void testAddInfo() {
        // Create a concrete instance of the protected‑constructor class
        ContextAwareBase instance = new ContextAwareBase() {};

        // Mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Wire the mock context into the instance
        instance.setContext(mockContext);

        // Call the method under test
        String testMessage = "test info message";
        instance.addInfo(testMessage);

        // Capture the Status that was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();

        // Verify that the captured status is an InfoStatus with the correct data
        assertTrue("Status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match the one passed to addInfo",
                testMessage, capturedStatus.getMessage());

        // In newer Logback versions the origin is stored as the object itself.
        // Verify that the origin object is the instance we passed and that the
        // string representation starts with the concrete class name.
        assertSame("Origin object should be the ContextAwareBase instance",
                instance, capturedStatus.getOriginObject());
        assertTrue("Origin string should start with the concrete class name",
                capturedStatus.getOrigin().startsWith(instance.getClass().getName()));
    }
}
