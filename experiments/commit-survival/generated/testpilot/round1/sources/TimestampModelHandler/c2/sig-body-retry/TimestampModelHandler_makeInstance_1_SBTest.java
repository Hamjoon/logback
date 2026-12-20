package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelHandlerBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the static factory method {@code TimestampModelHandler.makeInstance}.
 *
 * The original test failed because it tried to obtain the private field {@code context}
 * directly from {@link TimestampModelHandler}.  The field is actually declared in the
 * superclass {@link ModelHandlerBase}, so {@code getDeclaredField} on the concrete class
 * throws {@code NoSuchFieldException}.  The fixed test walks the class hierarchy until
 * it finds the field (or fails with a clear assertion message).
 */
public class TimestampModelHandler_makeInstance_1_SBTest {

    /**
     * Retrieves a {@link Field} with the given name from the supplied class or any of its
     * super‑classes.  If the field cannot be found, the test fails with an informative
     * message.
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String fieldName) {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // continue searching in the superclass
                current = current.getSuperclass();
            }
        }
        fail("Field '" + fieldName + "' not found in class hierarchy of " + clazz.getName());
        // unreachable, but required for compilation
        return null;
    }

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase result = TimestampModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the result must be a non‑null TimestampModelHandler
        assertNotNull("Factory method returned null", result);
        assertThat("Returned object is not a TimestampModelHandler",
                result, instanceOf(TimestampModelHandler.class));

        // Additionally verify that the internal Context field was set correctly.
        // The field is declared in the superclass (ModelHandlerBase), so we locate it
        // by walking the class hierarchy.
        Field contextField = findFieldInHierarchy(TimestampModelHandler.class, "context");
        Object actualContext = contextField.get(result);
        assertSame("The handler's context field does not reference the supplied Context",
                mockContext, actualContext);
    }
}
