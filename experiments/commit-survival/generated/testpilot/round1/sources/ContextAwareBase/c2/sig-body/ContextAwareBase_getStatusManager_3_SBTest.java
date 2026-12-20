package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextAwareBase_getStatusManager_3_SBTest {

    @Test
    public void testGetStatusManager() {
        // Scenario 1: context is null -> should return null
        ContextAwareBase base = new ContextAwareBase();
        assertNull("StatusManager should be null when context is not set", base.getStatusManager());

        // Scenario 2: context is set -> should return the context's StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        base.setContext(mockContext);
        assertSame("StatusManager should be the one provided by the context",
                mockStatusManager, base.getStatusManager());
    }
}
