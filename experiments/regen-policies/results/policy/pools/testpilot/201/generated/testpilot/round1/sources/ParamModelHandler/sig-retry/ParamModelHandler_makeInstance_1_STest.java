package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Unit test for {@link ParamModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The original test tried to access the private fields {@code context} and
 * {@code interpretationContext} directly on {@link ModelHandlerBase}.  In newer
 * versions of Logback these fields are declared in the concrete subclass
 * (or are otherwise not present on {@code ModelHandlerBase}), which caused a
 * {@code NoSuchFieldException}.  The test below now walks the class hierarchy
 * to locate the fields, making it robust against such implementation changes.
 */
public class ParamModelHandler_makeInstance_1_STest {

    /**
     * Retrieves a {@link Field} with the given name from the supplied class or any
     * of its super‑classes.  The field is made accessible before being returned.
     *
     * @param start the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findField(Class<?> start, String name) throws NoSuchFieldException {
        Class<?> current = start;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                // continue searching in the superclass
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mock collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ParamModelHandler.makeInstance(mockContext, mockIc);

        // Assert: the returned object is non‑null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be a ParamModelHandler",
                handler instanceof ParamModelHandler);

        // Verify that the internal fields were correctly initialised.
        // The fields may be declared in the concrete class or a superclass,
        // therefore we locate them by walking the hierarchy.
        Field ctxField = findField(handler.getClass(), "context");
        Object actualContext = ctxField.get(handler);
        assertSame("Context field should be the mock passed to makeInstance",
                mockContext, actualContext);

        Field icField = findField(handler.getClass(), "interpretationContext");
        Object actualIc = icField.get(handler);
        assertSame("ModelInterpretationContext field should be the mock passed to makeInstance",
                mockIc, actualIc);
    }
}
