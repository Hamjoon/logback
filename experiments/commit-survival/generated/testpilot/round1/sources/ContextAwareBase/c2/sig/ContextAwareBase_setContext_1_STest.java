package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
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
     * A concrete subclass exposing the protected fields for verification.
     */
    private static class TestableContextAwareBase extends ContextAwareBase {
        Context getContextField() {
            return this.context;
        }

        StatusManager getStatusManagerField() {
            return this.statusManager;
        }
    }

    @Test
    public void testSetContext() {
        // Arrange: create mocks
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        TestableContextAwareBase instance = new TestableContextAwareBase();

        // Act: set a non‑null context
        instance.setContext(mockContext);

        // Assert: fields are correctly populated
        assertSame("Context should be stored", mockContext, instance.getContextField());
        assertSame("StatusManager should be taken from the context", mockStatusManager,
                instance.getStatusManagerField());

        // Act: set a null context (should clear fields)
        instance.setContext(null);

        // Assert: fields are cleared
        assertNull("Context should be cleared when null is passed", instance.getContextField());
        assertNull("StatusManager should be cleared when null context is passed",
                instance.getStatusManagerField());
    }
}
