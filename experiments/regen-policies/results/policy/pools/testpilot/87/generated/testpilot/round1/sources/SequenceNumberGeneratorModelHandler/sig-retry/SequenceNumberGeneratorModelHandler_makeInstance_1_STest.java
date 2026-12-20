package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Unit test for {@link SequenceNumberGeneratorModelHandler#makeInstance(Context, Object)}.
 *
 * <p>The original test relied on {@code ModelInterpretationContext}, which is not present in the
 * current version of the library. This revised test verifies that the static factory method
 * returns a non‑null handler of the expected concrete type. It also checks, via reflection,
 * that the handler does not retain a model when the interpretation context argument is {@code null}
 * (the only safe value we can pass without the missing class).</p>
 */
public class SequenceNumberGeneratorModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance_withoutInterpretationContext() throws Exception {
        // Arrange – create a mock Context (the handler does not use it directly in this test).
        Context mockContext = Mockito.mock(Context.class);

        // Act – invoke the static factory method with a null interpretation context.
        Object handlerObj = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, null);

        // Assert – the returned object must be a non‑null instance of the concrete handler class.
        assertNotNull("makeInstance should not return null", handlerObj);
        assertThat(handlerObj, instanceOf(SequenceNumberGeneratorModelHandler.class));

        // Cast to the concrete type to inspect its internal state via reflection.
        SequenceNumberGeneratorModelHandler handler = (SequenceNumberGeneratorModelHandler) handlerObj;

        // The handler should not have a model when the interpretation context is null.
        // Try to obtain the model via a public getter; if it does not exist, fall back to the
        // private field named "model".
        Object model = null;
        try {
            Method getModelMethod = handler.getClass().getMethod("getModel");
            model = getModelMethod.invoke(handler);
        } catch (NoSuchMethodException ignored) {
            // No public getter – access the private field directly.
            Field modelField = handler.getClass().getDeclaredField("model");
            modelField.setAccessible(true);
            model = modelField.get(handler);
        }

        assertNull("Handler's model should be null when no interpretation context is supplied", model);
    }
}
