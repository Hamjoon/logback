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
        // ----- scenario 1: Context with a StatusManager is present -----
        // ContextAwareImpl requires a Context and an origin object in its constructor.
        // We can pass null for both because we set the context later via setContext().
        ContextAwareImpl ca = new ContextAwareImpl(null, null);
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        ca.setContext(mockContext);

        String testMessage = "Test info message";
        ca.addInfo(testMessage);

        // capture the Status that was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertTrue("The status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message should be preserved", testMessage, capturedStatus.getMessage());
        assertSame("Origin should be the ContextAwareImpl instance", ca, capturedStatus.getOrigin());

        // ----- scenario 2: No context set (should not throw and not interact with a manager) -----
        ContextAwareImpl caNoContext = new ContextAwareImpl(null, null); // no context assigned
        // calling addInfo should not result in any exception
        caNoContext.addInfo("Message without context");
        // there is no StatusManager to interact with, so just ensure no unexpected interactions
        // (the mock from scenario 1 should have no further interactions)
        Mockito.verifyNoMoreInteractions(mockStatusManager);
    }
}
