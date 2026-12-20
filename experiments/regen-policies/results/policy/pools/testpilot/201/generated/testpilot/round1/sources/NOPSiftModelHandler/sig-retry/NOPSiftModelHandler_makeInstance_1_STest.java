package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link NOPSiftModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The original test failed because it tried to obtain the fields {@code context}
 * and {@code interpretationContext} directly from {@link ModelHandlerBase} using
 * {@code getDeclaredField}. In some Logback versions these fields are declared
 * in a superclass of {@code ModelHandlerBase} (or are otherwise not directly
 * present), which caused a {@code NoSuchFieldException}. The fixed test now
 * searches the class hierarchy for the required fields, making the test robust
 * across Logback releases.
 */
public class NOPSiftModelHandler_makeInstance_1_STest {

    /**
     * Helper that walks up the class hierarchy to find a declared field with the
     * given name. Returns {@code null} if the field cannot be found.
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String fieldName) {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // try the superclass
                current = current.getSuperclass();
            }
        }
        return null;
    }

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, mockIc);

        // Assert: the returned handler is non‑null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned object should be an instance of NOPSiftModelHandler",
                handler instanceof NOPSiftModelHandler);

        // Verify that the internal fields have been set correctly using reflection
        try {
            // The fields are defined somewhere in the inheritance chain of the handler.
            Field contextField = findFieldInHierarchy(handler.getClass(), "context");
            assertNotNull("Field 'context' should exist in the handler hierarchy", contextField);
            Object actualContext = contextField.get(handler);
            assertSame("Context field should be the mock passed to makeInstance", mockContext, actualContext);

            Field icField = findFieldInHierarchy(handler.getClass(), "interpretationContext");
            assertNotNull("Field 'interpretationContext' should exist in the handler hierarchy", icField);
            Object actualIc = icField.get(handler);
            assertSame("InterpretationContext field should be the mock passed to makeInstance", mockIc, actualIc);
        } catch (IllegalAccessException e) {
            fail("Reflection failed while verifying internal state: " + e);
        }
    }
}
