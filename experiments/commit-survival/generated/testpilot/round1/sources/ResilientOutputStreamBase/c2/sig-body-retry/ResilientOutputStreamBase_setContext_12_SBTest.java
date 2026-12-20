package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ResilientOutputStreamBase_setContext_12_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link ResilientOutputStreamBase}
     * so that we can test the real {@code setContext} logic without using a mock of the
     * abstract class (which would hide the final {@code setContext} implementation).
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        @Override
        public void write(int b) {
            // No‑op – we are only interested in the context handling logic.
        }
    }

    @Test
    public void testSetContext() {
        // Arrange – create mocks for Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Use a real instance of the concrete test subclass
        ResilientOutputStreamBase ros = new TestResilientOutputStream();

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
