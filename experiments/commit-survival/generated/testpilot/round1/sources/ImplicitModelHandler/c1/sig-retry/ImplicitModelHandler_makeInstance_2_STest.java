package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImplicitModelHandler_makeInstance_2_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler must not be null
        assertNotNull("Handler should not be null", handler);

        // Assert: the handler must expose the same Context via the ContextAware contract
        assertTrue("Handler should implement ContextAware", handler instanceof ContextAware);
        ContextAware ca = (ContextAware) handler;
        assertSame("Context should be the one supplied to makeInstance", mockContext, ca.getContext());

        // Assert: the internal ModelInterpretationContext reference must be the one supplied.
        // The field name is not part of the public API, so we locate it via reflection.
        Field micField = null;
        // Try the known possible names first
        String[] possibleNames = {"mic", "modelInterpretationContext"};
        for (String name : possibleNames) {
            try {
                micField = ImplicitModelHandler.class.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException ignored) {
                // continue searching
            }
        }
        // If still not found, fall back to searching by type
        if (micField == null) {
            for (Field f : ImplicitModelHandler.class.getDeclaredFields()) {
                if (ModelInterpretationContext.class.isAssignableFrom(f.getType())) {
                    micField = f;
                    break;
                }
            }
        }
        assertNotNull("Could not locate the ModelInterpretationContext field in ImplicitModelHandler", micField);
        micField.setAccessible(true);
        Object actualMic = micField.get(handler);
        assertSame("ModelInterpretationContext should be the one supplied to makeInstance", mockMic, actualMic);
    }
}
