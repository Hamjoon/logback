package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_addInfo_6_STest {

    @Test
    public void testAddInfo() {
        // -----------------------------------------------------------------
        // 1. Verify that calling addInfo without a Context does not throw
        //    and does not attempt to add a status.
        // -----------------------------------------------------------------
        // The constructor of ContextAwareImpl requires a Context and an origin.
        // We pass a null Context and a dummy origin object.
        ContextAwareImpl withoutContext = new ContextAwareImpl(null, new Object());
        // should not throw NPE
        withoutContext.addInfo("message without context");

        // -----------------------------------------------------------------
        // 2. Verify that with a proper Context the method creates an
        //    InfoStatus with the correct message and origin and forwards it
        //    to the StatusManager.
        // -----------------------------------------------------------------
        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create an explicit origin object that we can later compare against
        Object origin = new Object();

        // Create the ContextAwareImpl with the mocked Context and the origin
        ContextAwareImpl withContext = new ContextAwareImpl(mockContext, origin);

        String testMessage = "test info message";
        withContext.addInfo(testMessage);

        // Capture the Status that was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();

        // The status must be an InfoStatus
        assertTrue("Captured status should be an instance of InfoStatus",
                capturedStatus instanceof InfoStatus);
        // The message must match the one we passed
        assertEquals("Message of the InfoStatus should match the input",
                testMessage, capturedStatus.getMessage());
        // The origin of the status must be the origin object we supplied
        assertSame("Origin of the status should be the origin object supplied to ContextAwareImpl",
                origin, capturedStatus.getOrigin());
    }
}
