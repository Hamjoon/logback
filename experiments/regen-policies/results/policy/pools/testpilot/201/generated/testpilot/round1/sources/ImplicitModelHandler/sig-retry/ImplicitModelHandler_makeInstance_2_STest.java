package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link ImplicitModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The original test tried to access a field named {@code mic} or a getter named
 * {@code getInterpretationContext}.  In the current Logback version the field name
 * has changed, therefore the test now discovers the field reflectively by type.
 */
public class ImplicitModelHandler_makeInstance_2_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the handler must be non‑null
        assertNotNull("Handler should not be null", handler);

        // The handler implements ContextAware – verify that the context was set correctly
        assertTrue("Handler should implement ContextAware", handler instanceof ContextAware);
        ContextAware ca = (ContextAware) handler;
        assertSame("Context should be the one supplied to makeInstance", mockContext, ca.getContext());

        // Verify that the ModelInterpretationContext reference is stored.
        // We look for a field of type ModelInterpretationContext (or a subclass) via reflection.
        java.lang.reflect.Field micField = null;
        for (java.lang.reflect.Field f : ImplicitModelHandler.class.getDeclaredFields()) {
            if (ModelInterpretationContext.class.isAssignableFrom(f.getType())) {
                micField = f;
                break;
            }
        }

        assertNotNull("ImplicitModelHandler should contain a field of type ModelInterpretationContext", micField);
        micField.setAccessible(true);
        Object storedMic = micField.get(handler);
        assertSame("ModelInterpretationContext should be the one supplied to makeInstance",
                mockMic, storedMic);
    }
}
