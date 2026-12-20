package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusUtil_addWarn_5_STest {

    @Test
    public void testAddWarn() {
        // ----- set up a ContextAware caller with a mock Context & StatusManager -----
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        ContextAware caller = Mockito.mock(ContextAware.class);
        Mockito.when(caller.getContext()).thenReturn(mockContext);

        // ----- invoke the method under test (instance method) -----
        new StatusUtil().addWarn(caller, "warn message");

        // ----- verify that a WarnStatus was added to the StatusManager -----
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(captor.capture());

        Status captured = captor.getValue();
        assertTrue("Captured status should be a WarnStatus", captured instanceof WarnStatus);
        assertEquals("warn message", captured.getMessage());
        assertSame("origin should be the caller", caller, captured.getOrigin());

        // ----- verify that a non‑ContextAware caller results in no interaction -----
        Mockito.reset(mockStatusManager);
        Object plainCaller = new Object();
        new StatusUtil().addWarn(plainCaller, "ignored message");
        Mockito.verifyNoInteractions(mockStatusManager);
    }
}
