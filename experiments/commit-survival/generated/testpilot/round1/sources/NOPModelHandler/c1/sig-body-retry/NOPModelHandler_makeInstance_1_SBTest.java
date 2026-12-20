package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link NOPModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class NOPModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPModelHandler handler = NOPModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is not null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertThat(handler, instanceOf(NOPModelHandler.class));

        // Additionally verify that the handler stores the supplied Context.
        // The 'context' field is declared in a superclass, so we locate it reflectively.
        Field contextField = findFieldRecursively(NOPModelHandler.class, "context");
        contextField.setAccessible(true);
        Object storedContext = contextField.get(handler);
        assertSame("The stored Context should be the one supplied to makeInstance",
                mockContext, storedContext);
    }

    /**
     * Walks up the class hierarchy to find a declared field with the given name.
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
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
