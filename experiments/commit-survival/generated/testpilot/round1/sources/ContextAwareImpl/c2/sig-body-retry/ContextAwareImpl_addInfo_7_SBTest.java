package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_addInfo_7_SBTest {

    @Test
    public void testAddInfo() {
        // Arrange: create a mocked Context/StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ContextAwareImpl requires a Context and an origin object in its constructor
        ContextAwareImpl contextAware = new ContextAwareImpl(mockContext, new Object());

        String testMessage = "test info message";
        RuntimeException testException = new RuntimeException("test cause");

        // Act: invoke the method under test
        contextAware.addInfo(testMessage, testException);

        // Assert: verify that an InfoStatus was added with the correct details
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Status should be an instance of InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should match the one supplied", testMessage, capturedStatus.getMessage());
        assertSame("Throwable should be the same instance supplied", testException, capturedStatus.getThrowable());
        assertSame("Origin should be the ContextAwareImpl instance", contextAware, capturedStatus.getOrigin());
    }
}
