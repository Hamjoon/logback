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
     * Simple concrete subclass exposing the protected getters for verification.
     */
    private static class TestableContextAware extends ContextAwareBase {
        Context getContextField() {
            // ContextAwareBase already provides a public getter
            return super.getContext();
        }

        StatusManager getStatusManagerField() {
            // ContextAwareBase already provides a public getter
            return super.getStatusManager();
        }
    }

    @Test
    public void testSetContext() {
        // Arrange
        TestableContextAware aware = new TestableContextAware();

        // Initially both fields should be null
        assertNull("Context should be null before setContext", aware.getContextField());
        assertNull("StatusManager should be null before setContext", aware.getStatusManagerField());

        // Mock a Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Act – set a non‑null context
        aware.setContext(mockContext);

        // Assert – fields are correctly populated
        assertSame("Context field should be the one supplied", mockContext, aware.getContextField());
        assertSame("StatusManager should be obtained from the context", mockStatusManager,
                aware.getStatusManagerField());

        // Act – set a null context (clears fields)
        aware.setContext(null);

        // Assert – both fields are cleared
        assertNull("Context should be cleared when null is set", aware.getContextField());
        assertNull("StatusManager should be cleared when null is set", aware.getStatusManagerField());
    }
}
