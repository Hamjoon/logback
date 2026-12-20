package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import java.lang.reflect.Field;

public class NOPSiftModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned object is not null and of the correct type
        assertNotNull("Handler should not be null", handler);
        assertThat("Handler should be an instance of NOPSiftModelHandler", handler, instanceOf(NOPSiftModelHandler.class));

        // Additionally, verify that the internal 'context' field (inherited from a superclass)
        // references the supplied mockContext
        Field contextField = findFieldInHierarchy(handler.getClass(), "context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("The handler's context should be the same as the one supplied", mockContext, actualContext);
    }

    /**
     * Walks up the class hierarchy to locate a declared field with the given name.
     *
     * @param clazz the class to start the search from
     * @param fieldName the name of the field to locate
     * @return the {@link Field} object representing the field
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(
                "Field '" + fieldName + "' not found in class hierarchy of " + clazz.getName());
    }
}
