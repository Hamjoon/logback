package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModelHandler_makeInstance_1_STest {

    /**
     * Helper that walks the class hierarchy of {@code obj} and returns the first
     * {@link Field} whose type is exactly {@code type}. If no such field exists
     * the test fails with a clear message.
     */
    private static Field findFieldByType(Object obj, Class<?> type) {
        Class<?> clazz = obj.getClass();
        while (clazz != null) {
            for (Field f : clazz.getDeclaredFields()) {
                if (f.getType() == type) {
                    f.setAccessible(true);
                    return f;
                }
            }
            clazz = clazz.getSuperclass();
        }
        fail("No field of type " + type.getSimpleName() + " found in the class hierarchy of "
                + obj.getClass().getName());
        return null; // unreachable – required for compilation
    }

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = IfModelHandler.makeInstance(mockContext, mockIc);

        // Assert: a non‑null handler is returned and it is of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of IfModelHandler",
                handler instanceof IfModelHandler);

        // Use reflection to verify that the internal fields were set correctly.
        // We do not rely on the exact field names (they may change between
        // Logback versions); we only require that a field of the appropriate
        // type exists and holds the supplied mock.
        Field contextField = findFieldByType(handler, Context.class);
        Object actualContext = contextField.get(handler);
        assertSame("The Context field should contain the supplied Context instance",
                mockContext, actualContext);

        Field icField = findFieldByType(handler, ModelInterpretationContext.class);
        Object actualIc = icField.get(handler);
        assertSame("The ModelInterpretationContext field should contain the supplied instance",
                mockIc, actualIc);
    }
}
