package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextAwareImpl_getStatusManager_4_SBTest {

    @Test
    public void testGetStatusManager() {
        // Create the object under test
        ContextAwareImpl impl = new ContextAwareImpl();

        // When no context has been set, the method must return null
        assertNull("StatusManager should be null when context is not set", impl.getStatusManager());

        // Prepare mocks
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Inject the mocked context
        impl.setContext(mockContext);

        // Now the method must return the StatusManager supplied by the context
        assertSame("StatusManager should be the one provided by the context",
                mockStatusManager, impl.getStatusManager());

        // Verify that the context's getStatusManager() was actually called
        Mockito.verify(mockContext).getStatusManager();
    }
}
