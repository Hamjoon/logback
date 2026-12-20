package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

/**
 * Tests for {@link TimestampModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class TimestampModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = TimestampModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object should be a non‑null TimestampModelHandler
        assertNotNull("makeInstance should not return null", handler);
        assertThat("Handler should be an instance of TimestampModelHandler",
                handler, instanceOf(TimestampModelHandler.class));

        // Verify that the handler stores the same Context instance that was passed.
        // The 'context' field lives in a superclass (ContextAwareBase), so we search
        // the class hierarchy for it.
        java.lang.reflect.Field ctxField = findField(handler.getClass(), "context");
        ctxField.setAccessible(true);
        Object storedContext = ctxField.get(handler);
        assertSame("Handler should store the Context passed to makeInstance",
                mockContext, storedContext);
    }

    /**
     * Walks up the class hierarchy to locate a declared field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name to look for
     * @return the {@link java.lang.reflect.Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static java.lang.reflect.Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(
                "Field '" + name + "' not found in class hierarchy of " + clazz.getName());
    }
}
