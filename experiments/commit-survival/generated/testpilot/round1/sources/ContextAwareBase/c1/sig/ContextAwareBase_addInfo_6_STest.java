package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareBase_addInfo_6_STest {

    @Test
    public void testAddInfo() {
        // Arrange: create a ContextAwareBase instance and mock its Context/StatusManager
        ContextAwareBase base = new ContextAwareBase();
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        base.setContext(mockContext);

        // Act: invoke the method under test
        String testMessage = "test info message";
        base.addInfo(testMessage);

        // Assert: verify that an InfoStatus with the correct message was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match the one passed to addInfo", testMessage, capturedStatus.getMessage());
        assertSame("Origin of the status should be the ContextAwareBase instance", base, capturedStatus.getOrigin());
        assertNull("Throwable should be null when addInfo(String) is used", capturedStatus.getThrowable());
    }
}
