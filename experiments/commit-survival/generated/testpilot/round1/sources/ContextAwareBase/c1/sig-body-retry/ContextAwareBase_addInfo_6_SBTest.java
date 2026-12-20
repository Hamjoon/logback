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

    // Simple concrete subclass of ContextAwareBase to exercise the protected methods.
    private static class TestAware extends ContextAwareBase {
        // No additional behaviour needed.
    }

    @Test
    public void testAddInfo() {
        // Arrange: mock Context and StatusManager.
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the object under test and inject the mocked context.
        TestAware aware = new TestAware();
        aware.setContext(mockContext);

        // Act: call addInfo with a test message.
        String testMessage = "test info message";
        aware.addInfo(testMessage);

        // Assert: verify that a single InfoStatus was added to the StatusManager.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Captured status should be an InfoStatus", captured instanceof InfoStatus);
        assertEquals("Message should match the one supplied to addInfo", testMessage, captured.getMessage());

        // The origin stored by ContextAwareBase is the instance itself, not its class name.
        // Therefore we verify that the origin is an instance of the concrete class and that its
        // runtime class name matches the expected one.
        Object origin = captured.getOrigin();
        assertNotNull("Origin should not be null", origin);
        assertTrue("Origin should be an instance of the concrete class",
                origin instanceof TestAware);
        assertEquals("Origin's class name should be the concrete class name",
                TestAware.class.getName(),
                origin.getClass().getName());
    }
}
