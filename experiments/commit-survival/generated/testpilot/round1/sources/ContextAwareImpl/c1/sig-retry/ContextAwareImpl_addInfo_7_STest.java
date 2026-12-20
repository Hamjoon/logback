package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_addInfo_7_STest {

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Origin object that will be stored inside the Status
        Object origin = new Object();

        // Create the object under test using the constructor that requires a Context and an origin
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, origin);

        String testMessage = "Test info message";
        RuntimeException testException = new RuntimeException("Test cause");

        // Act: invoke the method under test
        contextAware.addInfo(testMessage, testException);

        // Assert: verify that an InfoStatus with the correct data was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match", testMessage, capturedStatus.getMessage());
        assertSame("Throwable should be the one passed in",
                testException, ((InfoStatus) capturedStatus).getThrowable());
        assertSame("Origin should be the object supplied to the constructor",
                origin, capturedStatus.getOrigin());
    }
}
