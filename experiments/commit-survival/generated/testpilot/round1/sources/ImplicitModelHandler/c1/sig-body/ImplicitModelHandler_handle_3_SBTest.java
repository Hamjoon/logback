package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImplicitModelHandler_handle_3_SBTest {

    @Test
    public void testHandle_whenObjectStackIsEmpty_setsInErrorFlag() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create the handler under test
        ImplicitModelHandler handler = new ImplicitModelHandler();

        // The early‑exit path does not need a real Context or BeanDescriptionCache,
        // but the handler expects those fields to exist.  We set them to null
        // (or a mock) via reflection to avoid NPEs if the implementation touches them.
        setField(handler, "context", Mockito.mock(Context.class));
        setField(handler, "beanDescriptionCache", null); // not used in this path

        // Mock ModelInterpretationContext to report an empty object stack
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.isObjectStackEmpty()).thenReturn(true);

        // The model argument is not used when the stack is empty, but we provide a mock
        Model model = Mockito.mock(ImplicitModel.class);

        // Act ----------------------------------------------------------------
        handler.handle(mic, model);

        // Assert -------------------------------------------------------------
        // The handler should have set its internal 'inError' flag to true.
        boolean inError = (boolean) getField(handler, "inError");
        assertTrue("Handler should be in error state when object stack is empty", inError);
    }

    // -----------------------------------------------------------------------
    // Helper methods to set / get private fields via reflection
    // -----------------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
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
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
