package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareImpl_addWarn_8_STest {

    @Test
    public void testAddWarn() {
        // ---------- scenario 1 : ContextAwareImpl with a non‑null Context ----------
        // mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // create the object under test
        ContextAwareImpl aware = new ContextAwareImpl(mockContext, "myAware");

        // invoke the method under test
        String warningMessage = "Something went wrong";
        aware.addWarn(warningMessage);

        // capture the Status that was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();

        // verify that a WarnStatus was created with the correct message and origin
        assertTrue("Status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        assertEquals("Message should match the one passed to addWarn", warningMessage, capturedStatus.getMessage());

        // In the current Logback implementation the origin of the status is the
        // name supplied to ContextAwareImpl, not the instance itself.
        assertEquals("Origin of the status should be the ContextAwareImpl name",
                aware.getName(), capturedStatus.getOrigin());

        // ---------- scenario 2 : ContextAwareImpl with a null Context ----------
        // No exception should be thrown and no interaction with a StatusManager should occur
        ContextAwareImpl awareWithoutContext = new ContextAwareImpl(null, "noCtx");
        awareWithoutContext.addWarn("Message that will be ignored");
        // nothing to verify – the test passes if no exception is thrown
    }
}
