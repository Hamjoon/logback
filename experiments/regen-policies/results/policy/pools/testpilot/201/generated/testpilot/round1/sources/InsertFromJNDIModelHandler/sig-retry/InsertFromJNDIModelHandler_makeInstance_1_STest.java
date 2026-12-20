package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.InsertFromJNDIModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Unit test for {@link InsertFromJNDIModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The test verifies that the static factory method returns a non‑null handler of the expected
 * concrete type and that the supplied {@link Context} and {@link ModelInterpretationContext}
 * are correctly stored inside the created handler. Because the fields are protected in a
 * superclass, the test obtains them via reflection, walking the class hierarchy until the
 * field is found.
 */
public class InsertFromJNDIModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        Object handler = InsertFromJNDIModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the handler must be non‑null and of the concrete type InsertFromJNDIModelHandler
        assertNotNull("makeInstance should not return null", handler);
        assertThat(handler, instanceOf(InsertFromJNDIModelHandler.class));

        // Verify that the protected fields "context" and "modelInterpretationContext"
        // contain the objects we passed in. The fields may be declared in a superclass,
        // so we search the whole class hierarchy.
        Field ctxField = findFieldRecursively(handler.getClass(), "context");
        ctxField.setAccessible(true);
        Object storedContext = ctxField.get(handler);
        assertSame("Stored Context should be the same instance passed to makeInstance",
                mockContext, storedContext);

        Field micField = findFieldRecursively(handler.getClass(), "modelInterpretationContext");
        micField.setAccessible(true);
        Object storedMic = micField.get(handler);
        assertSame("Stored ModelInterpretationContext should be the same instance passed to makeInstance",
                mockMic, storedMic);
    }

    /**
     * Walks up the class hierarchy to locate a declared field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findFieldRecursively(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                // try the superclass
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
