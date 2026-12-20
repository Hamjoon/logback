package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_getSiftingModelProcessor_1_SBTest {

    @Test
    public void testGetSiftingModelProcessor() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create the factory and inject the required collaborators
        // ------------------------------------------------------------
        // Mock the Context that Logback would normally provide
        Context mockContext = Mockito.mock(Context.class);

        // Mock the parent ModelInterpretationContext that the factory expects
        ModelInterpretationContext mockParentMic = Mockito.mock(ModelInterpretationContext.class);
        // The factory's inner class overrides hasDependers, but we do not need any
        // behaviour from the mock for this test.

        // Instantiate the factory. The generic type parameter of the factory
        // represents the logging event type; we can safely use Object for the
        // purpose of this unit test.
        AppenderFactoryUsingSiftModel<Object> factory = new AppenderFactoryUsingSiftModel<>();

        // Use reflection to set the private fields 'context' and 'parentMic'
        // – they are package‑private in the real Logback source, but we guard
        //   against any visibility changes.
        setField(factory, "context", mockContext);
        setField(factory, "parentMic", mockParentMic);

        // ------------------------------------------------------------
        // Act – obtain the SiftProcessor
        // ------------------------------------------------------------
        SiftProcessor<Object> siftProcessor = factory.getSiftingModelProcessor("anyValue");

        // ------------------------------------------------------------
        // Assert – the processor is not null and contains the expected handlers
        // ------------------------------------------------------------
        assertNotNull("The returned SiftProcessor must not be null", siftProcessor);

        // The SiftProcessor (via its superclass ModelProcessor) stores handlers
        // in a private Map<Class<? extends Model>, ?> called 'handlerMap'.
        // We retrieve that map via reflection.
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, ?> handlerMap =
                (Map<Class<? extends Model>, ?>) getField(siftProcessor, "handlerMap");

        // Verify that each required model class has a handler registered.
        assertTrue("ParamModel handler must be present", handlerMap.containsKey(ParamModel.class));
        assertTrue("PropertyModel handler must be present", handlerMap.containsKey(PropertyModel.class));
        assertTrue("ImplicitModel handler must be present", handlerMap.containsKey(ImplicitModel.class));
        assertTrue("AppenderModel handler must be present", handlerMap.containsKey(AppenderModel.class));
        assertTrue("SiftModel handler must be present", handlerMap.containsKey(SiftModel.class));
    }

    // ------------------------------------------------------------------------
    // Helper reflection utilities
    // ------------------------------------------------------------------------
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
