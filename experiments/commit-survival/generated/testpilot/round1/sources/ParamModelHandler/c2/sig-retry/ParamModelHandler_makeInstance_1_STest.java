package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link ParamModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The original test tried to access the protected fields {@code context} and {@code ic}
 * directly on {@link ModelHandlerBase}.  In newer Logback versions those fields are
 * declared in the concrete subclass hierarchy, so a simple {@code ModelHandlerBase.class.getDeclaredField(...)}
 * throws {@link NoSuchFieldException}.  The test below walks the class hierarchy
 * to locate the fields, making it robust against such implementation changes.
 */
public class ParamModelHandler_makeInstance_1_STest {

    /**
     * Retrieves a {@link Field} with the given name from the supplied object's class
     * hierarchy.  The field is made accessible before being returned.
     *
     * @param obj  the object whose class hierarchy should be inspected
     * @param name the name of the field to locate
     * @return the {@link Field} instance
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findFieldInHierarchy(Object obj, String name) throws NoSuchFieldException {
        Class<?> clazz = obj.getClass();
        while (clazz != null) {
            try {
                Field f = clazz.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // try superclass
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + obj.getClass());
    }

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ParamModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned object is non‑null and of the correct concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of ParamModelHandler",
                handler instanceof ParamModelHandler);

        // Verify that the protected fields were correctly initialised.
        // The fields may be declared in a subclass, so we search the hierarchy.
        Field contextField = findFieldInHierarchy(handler, "context");
        Object actualContext = contextField.get(handler);
        assertSame("Handler's context field should be the same instance passed to makeInstance",
                mockContext, actualContext);

        Field icField = findFieldInHierarchy(handler, "ic");
        Object actualIC = icField.get(handler);
        assertSame("Handler's ic field should be the same instance passed to makeInstance",
                mockIC, actualIC);
    }
}
