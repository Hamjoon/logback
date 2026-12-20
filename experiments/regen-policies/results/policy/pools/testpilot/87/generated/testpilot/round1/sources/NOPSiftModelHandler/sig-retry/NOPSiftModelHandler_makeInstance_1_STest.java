package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class NOPSiftModelHandler_makeInstance_1_STest {

    /**
     * Helper that walks up the class hierarchy looking for a declared field.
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
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // try the superclass
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned object is not null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned object should be an instance of NOPSiftModelHandler",
                handler instanceof NOPSiftModelHandler);

        // Verify that the 'context' field (declared in ContextAwareBase) has been set correctly
        Field contextField = findFieldRecursively(handler.getClass(), "context");
        Object actualContext = contextField.get(handler);
        assertSame("Context field should be the same instance passed to makeInstance",
                mockContext, actualContext);

        // Verify that the 'interpretationContext' field (declared in ModelHandlerBase) has been set correctly
        Field icField = findFieldRecursively(handler.getClass(), "interpretationContext");
        Object actualIC = icField.get(handler);
        assertSame("InterpretationContext field should be the same instance passed to makeInstance",
                mockIC, actualIC);
    }
}
