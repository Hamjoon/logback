package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ImportModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ImportModelHandler.makeInstance(mockContext, mockMic);

        // Assert: basic contract checks
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of ImportModelHandler",
                handler instanceof ImportModelHandler);

        // The handler should retain the supplied Context
        assertSame("Handler should store the supplied Context",
                mockContext, handler.getContext());

        // Verify that the handler is configured to handle ImportModel elements.
        // Prefer a public accessor if it exists; otherwise fall back to reflection.
        Class<?> configuredModelClass = null;

        // 1️⃣ Try a public getModelClass() method (present in newer Logback versions)
        try {
            Method getModelClassMethod = handler.getClass().getMethod("getModelClass");
            configuredModelClass = (Class<?>) getModelClassMethod.invoke(handler);
        } catch (NoSuchMethodException ignored) {
            // continue to reflection fallback
        } catch (Exception e) {
            fail("Unable to invoke getModelClass(): " + e.getMessage());
        }

        // 2️⃣ If no public method, inspect the (possibly private) field in the superclass
        if (configuredModelClass == null) {
            try {
                Field modelClassField = ModelHandlerBase.class.getDeclaredField("modelClass");
                modelClassField.setAccessible(true);
                configuredModelClass = (Class<?>) modelClassField.get(handler);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                fail("Unable to verify the modelClass field via reflection: " + e.getMessage());
            }
        }

        // Finally, assert that the configured model class is ImportModel
        assertEquals("Handler should be configured for ImportModel",
                ImportModel.class, configuredModelClass);
    }
}
