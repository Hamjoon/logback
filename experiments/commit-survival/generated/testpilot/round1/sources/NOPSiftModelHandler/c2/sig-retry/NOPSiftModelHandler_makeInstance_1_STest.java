package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

public class NOPSiftModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mock collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, mockIC);

        // Assert: basic contract – non‑null and correct type
        assertNotNull("makeInstance should not return null", handler);
        assertThat("Returned object should be a NOPSiftModelHandler", handler, instanceOf(NOPSiftModelHandler.class));

        // Assert: the handler should have received the supplied Context and ModelInterpretationContext
        try {
            // locate the 'context' field (declared in a superclass, e.g. ContextAwareBase)
            Field ctxField = findField(handler.getClass(), "context");
            Object ctxValue = ctxField.get(handler);
            assertSame("Context should be stored in the handler", mockContext, ctxValue);

            // locate the 'interpretationContext' field (declared in ModelHandlerBase)
            Field icField = findField(handler.getClass(), "interpretationContext");
            Object icValue = icField.get(handler);
            assertSame("ModelInterpretationContext should be stored in the handler", mockIC, icValue);
        } catch (Exception e) {
            fail("Reflection failed while verifying internal state: " + e);
        }
    }

    /**
     * Walks up the class hierarchy to find a declared field with the given name.
     *
     * @param start the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object, made accessible
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findField(Class<?> start, String name) throws NoSuchFieldException {
        Class<?> cls = start;
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
