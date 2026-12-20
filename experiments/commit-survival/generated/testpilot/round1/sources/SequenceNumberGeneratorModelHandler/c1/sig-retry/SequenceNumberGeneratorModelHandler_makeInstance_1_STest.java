package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.SequenceNumberGeneratorModelHandler;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Unit test for {@link SequenceNumberGeneratorModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The factory method returns a non‑null handler.</li>
 *   <li>The returned handler is an instance of {@link SequenceNumberGeneratorModelHandler}.</li>
 *   <li>The handler stores the supplied {@link Context} instance.</li>
 *   <li>The handler is configured to handle {@link SequenceNumberGeneratorModel}.</li>
 * </ul>
 */
public class SequenceNumberGeneratorModelHandler_makeInstance_1_STest {

    /**
     * Retrieves a {@link Field} with the given {@code name} from {@code clazz} or any of its super‑classes.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // continue searching in the superclass
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = SequenceNumberGeneratorModelHandler.makeInstance(mockContext, mockMic);

        // Assert: basic sanity checks
        assertNotNull("makeInstance should never return null", handler);
        assertTrue("Handler should be an instance of SequenceNumberGeneratorModelHandler",
                handler instanceof SequenceNumberGeneratorModelHandler);

        // Verify that the handler retained the supplied Context.
        // The field may be declared in the concrete class or any superclass, so we search the hierarchy.
        Field contextField = findField(handler.getClass(), "context");
        Object actualContext = contextField.get(handler);
        assertSame("The handler must retain the Context supplied to makeInstance", mockContext, actualContext);

        // Verify that the handler is configured to handle SequenceNumberGeneratorModel.
        // The field that stores the model class is called "modelClass" in the Logback source.
        Field modelClassField = findField(handler.getClass(), "modelClass");
        Object modelClass = modelClassField.get(handler);
        assertEquals("Handler should be configured for SequenceNumberGeneratorModel",
                SequenceNumberGeneratorModel.class, modelClass);
    }
}
