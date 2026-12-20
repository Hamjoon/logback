package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_setContext_12_SBTest {

    @Test
    public void testSetContext() {
        // Arrange – create mocks for Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a real‑method mock of the abstract class so that the concrete
        // implementation of setContext (and getContext) is exercised.
        ResilientOutputStreamBase ros = mock(ResilientOutputStreamBase.class, CALLS_REAL_METHODS);

        // Pre‑condition: the context should be null
        assertNull("Context should be null before setContext is called", ros.getContext());

        // Act – set a non‑null context
        ros.setContext(mockContext);

        // Assert – the context field is updated and the status manager is obtained
        assertSame("Context should be the one that was set", mockContext, ros.getContext());
        verify(mockContext, times(1)).getStatusManager();

        // Act – set a null context
        ros.setContext(null);

        // Assert – the context field is cleared
        assertNull("Context should be null after setting null", ros.getContext());
    }
}
