package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareBase#setContext(Context)}.
 */
public class ContextAwareBase_setContext_1_STest {

    /**
     * Simple concrete subclass that exposes the protected fields of {@link ContextAwareBase}
     * for verification.
     */
    private static class TestableContextAware extends ContextAwareBase {
        Context getContext() {
            return this.context;
        }

        StatusManager getStatusManager() {
            return this.statusManager;
        }
    }

    @Test
    public void testSetContext() {
        // Arrange: create the testable instance and verify initial state.
        TestableContextAware aware = new TestableContextAware();
        assertNull("Context should be null before setContext", aware.getContext());
        assertNull("StatusManager should be null before setContext", aware.getStatusManager());

        // Mock a Context that returns a mocked StatusManager.
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Act: set a non‑null context.
        aware.setContext(mockContext);

        // Assert: the internal fields are correctly populated.
        assertSame("Context should be the one that was set", mockContext, aware.getContext());
        assertSame("StatusManager should be obtained from the Context", mockStatusManager, aware.getStatusManager());

        // Act: set a null context to clear the fields.
        aware.setContext(null);

        // Assert: both fields are cleared.
        assertNull("Context should be cleared when null is passed", aware.getContext());
        assertNull("StatusManager should be cleared when null is passed", aware.getStatusManager());
    }
}
