package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link NOPModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class NOPModelHandler_makeInstance_1_SBTest {

    /**
     * Retrieves a {@link Field} with the given name from the supplied class or any of its super‑classes.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object, made accessible
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPModelHandler handler = NOPModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is non‑null and of the correct type
        assertNotNull("Handler should not be null", handler);
        assertThat("Handler should be an instance of NOPModelHandler",
                handler, Matchers.instanceOf(NOPModelHandler.class));

        // Assert: the internal Context field of the handler is the one we passed in
        // The field may be declared in a superclass, so we search the hierarchy.
        Field contextField = findFieldInHierarchy(NOPModelHandler.class, "context");
        Object actualContext = contextField.get(handler);
        assertSame("Handler should retain the supplied Context", mockContext, actualContext);
    }
}
