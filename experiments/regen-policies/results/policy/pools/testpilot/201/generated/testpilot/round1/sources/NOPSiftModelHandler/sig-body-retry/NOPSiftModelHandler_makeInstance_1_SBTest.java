package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link NOPSiftModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The original test failed with {@code NoSuchFieldException: context} because the
 * {@code context} field is declared in a superclass of {@code NOPSiftModelHandler}
 * (namely {@code SiftModelHandler}).  The test now walks the class hierarchy to
 * locate the field before accessing it.
 */
public class NOPSiftModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned object is not null and of the correct type
        assertNotNull("Handler should not be null", handler);
        assertThat("Handler should be an instance of NOPSiftModelHandler", handler, instanceOf(NOPSiftModelHandler.class));

        // Additionally verify that the internal Context field was set to the supplied mock.
        // The field lives in a superclass, so we search the hierarchy.
        Field contextField = findFieldInHierarchy(handler.getClass(), "context");
        assertNotNull("The 'context' field should exist in the class hierarchy", contextField);
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("The internal context should be the one supplied to makeInstance", mockContext, actualContext);
    }

    /**
     * Walks up the class hierarchy to locate a declared field with the given name.
     *
     * @param start the class where the search starts
     * @param name  the field name to look for
     * @return the {@link Field} if found, otherwise {@code null}
     */
    private static Field findFieldInHierarchy(Class<?> start, String name) {
        Class<?> clazz = start;
        while (clazz != null) {
            try {
                return clazz.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                // Continue searching in the superclass
                clazz = clazz.getSuperclass();
            }
        }
        return null;
    }
}
