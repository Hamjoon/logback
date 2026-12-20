package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the static factory method {@code SiftModelHandler.makeInstance(Context, ModelInterpretationContext)}.
 *
 * The original test used non‑existent setters/getters on {@link SiftModel} and {@link SiftModelHandler}.
 * This version sets the required fields via reflection and reads them back the same way,
 * keeping the test independent of the internal API while still verifying that the
 * {@code makeInstance} method copies the configuration correctly.
 */
public class SiftModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a mock Context
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        // -----------------------------------------------------------------
        // Arrange – create a SiftModel and populate it via reflection
        // -----------------------------------------------------------------
        SiftModel siftModel = new SiftModel();
        setField(siftModel, "discriminatorKey", "myKey");
        setField(siftModel, "defaultValue", "defaultVal");
        setField(siftModel, "timeout", 123L);
        setField(siftModel, "maxDepth", 5);
        setField(siftModel, "maxSize", 10);
        setField(siftModel, "maxFiles", 2);

        // -----------------------------------------------------------------
        // Arrange – create a ModelInterpretationContext and inject the model
        // -----------------------------------------------------------------
        ModelInterpretationContext ic = new ModelInterpretationContext();
        setField(ic, "model", siftModel);   // the field name used inside the class

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        SiftModelHandler handler = SiftModelHandler.makeInstance(mockContext, ic);

        // -----------------------------------------------------------------
        // Assert – the handler is correctly instantiated and configured
        // -----------------------------------------------------------------
        assertNotNull("Handler should not be null", handler);
        assertEquals("myKey",      getField(handler, "discriminatorKey"));
        assertEquals("defaultVal", getField(handler, "defaultValue"));
        assertEquals(123L,         getField(handler, "timeout"));
        assertEquals(5,           getField(handler, "maxDepth"));
        assertEquals(10,          getField(handler, "maxSize"));
        assertEquals(2,           getField(handler, "maxFiles"));
    }

    // -----------------------------------------------------------------
    // Helper methods for reflective field access
    // -----------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> c = clazz;
        while (c != null) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException(
                "Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
