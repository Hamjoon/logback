package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextAwareBase_getStatusManager_3_SBTest {

    @Test
    public void testGetStatusManager() {
        // Create the object under test
        ContextAwareBase base = new ContextAwareBase();

        // 1. When no context is set, getStatusManager() should return null
        assertNull("StatusManager should be null when context is not set", base.getStatusManager());

        // 2. When a context is set, getStatusManager() should delegate to the context
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        base.setContext(mockContext);
        assertSame("StatusManager should be the one provided by the context",
                mockStatusManager, base.getStatusManager());
    }
}
