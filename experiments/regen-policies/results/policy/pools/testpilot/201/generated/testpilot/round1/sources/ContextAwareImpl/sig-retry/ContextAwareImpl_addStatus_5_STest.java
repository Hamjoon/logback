package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ContextAwareImpl_addStatus_5_STest {

    @Test
    public void testAddStatus() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock a Context and a StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        // The Status to be added
        Status testStatus = new InfoStatus("test info", null);

        // When the context is asked for its StatusManager, return the mock
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ----- Act & Assert for Context‑aware path ----------------------------
        // ContextAwareImpl does not have a no‑arg constructor in this version;
        // it requires a Context and an origin Object.  We can pass nulls because
        // we will set the context explicitly afterwards.
        ContextAwareImpl implWithContext = new ContextAwareImpl(null, null);
        implWithContext.setContext(mockContext);
        implWithContext.addStatus(testStatus);

        // Verify that the status was delegated to the StatusManager obtained from the Context
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(testStatus);

        // ----- Act & Assert for direct StatusManager path --------------------
        // Reset interactions on the mock to isolate the second scenario
        Mockito.reset(mockStatusManager);

        ContextAwareImpl implWithStatusManager = new ContextAwareImpl(null, null);

        // The class does not expose a public setStatusManager method, so we set the
        // private/protected field via reflection.
        Field smField = ContextAwareImpl.class.getDeclaredField("statusManager");
        smField.setAccessible(true);
        smField.set(implWithStatusManager, mockStatusManager);

        implWithStatusManager.addStatus(testStatus);

        // Verify that the status was added directly via the injected StatusManager
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(testStatus);
    }
}
