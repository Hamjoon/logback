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
        // Arrange: mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of ContextAwareBase and set the mocked context
        ContextAwareBase base = new ContextAwareBase();
        base.setContext(mockContext);

        // Act: invoke addInfo with a test message
        String testMessage = "test info message";
        base.addInfo(testMessage);

        // Assert: verify that a Status was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        InfoStatus infoStatus = (InfoStatus) capturedStatus;

        assertEquals("Message should match the one passed to addInfo", testMessage, infoStatus.getMessage());
        assertSame("Origin of the status should be the ContextAwareBase instance", base, infoStatus.getOrigin());
    }
}
