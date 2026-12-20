package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ImplicitModelHandler_handle_3_SBTest {

    @Test
    public void testHandle_whenObjectStackIsEmpty_setsInErrorFlag() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Mock the required constructor arguments
        Context context = Mockito.mock(Context.class);

        // BeanDescriptionCache lives in the same package as the handler.
        // Load it reflectively to avoid a direct compile‑time dependency.
        Class<?> cacheClass = Class.forName("ch.qos.logback.core.model.processor.BeanDescriptionCache");
        Object beanCache = Mockito.mock(cacheClass);

        // Construct the handler via the (Context, BeanDescriptionCache) constructor.
        Constructor<ImplicitModelHandler> ctor =
                ImplicitModelHandler.class.getConstructor(Context.class, cacheClass);
        ImplicitModelHandler handler = ctor.newInstance(context, beanCache);

        // ------------------------------------------------------------
        // Mock ModelInterpretationContext (the class is not on the test classpath,
        // so we load it reflectively and create a mock that returns true for
        // isObjectStackEmpty()).
        // ------------------------------------------------------------
        Class<?> micClass = Class.forName("ch.qos.logback.core.joran.spi.ModelInterpretationContext");
        Object mic = Mockito.mock(micClass, invocation -> {
            if ("isObjectStackEmpty".equals(invocation.getMethod().getName())) {
                return true;                     // the early‑exit condition
            }
            // default behaviour for any other method
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });

        // The model argument is not used when the stack is empty.
        Model model = Mockito.mock(ImplicitModel.class);

        // ------------------------------------------------------------
        // Act – invoke the handler reflectively (avoids a compile‑time
        // dependency on ModelInterpretationContext).
        // ------------------------------------------------------------
        Method handleMethod = ImplicitModelHandler.class.getMethod("handle", micClass, Model.class);
        handleMethod.invoke(handler, mic, model);

        // ------------------------------------------------------------
        // Assert – the private 'inError' flag must be true.
        // ------------------------------------------------------------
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
