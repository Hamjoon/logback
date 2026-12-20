package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SiftModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        SiftModelHandler handler = SiftModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned object is not null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned object should be an instance of SiftModelHandler",
                handler instanceof SiftModelHandler);

        // Use reflection to verify that the handler stored the supplied context.
        // Walk the class hierarchy until we find the 'context' field.
        Class<?> searchClass = SiftModelHandler.class;
        Field contextField = null;
        while (searchClass != null) {
            try {
                contextField = searchClass.getDeclaredField("context");
                break; // field found
            } catch (NoSuchFieldException e) {
                searchClass = searchClass.getSuperclass(); // continue up the hierarchy
            }
        }
        assertNotNull("Field 'context' should exist in SiftModelHandler hierarchy", contextField);
        contextField.setAccessible(true);
        Object storedContext = contextField.get(handler);
        assertSame("Handler should retain the Context passed to makeInstance",
                mockContext, storedContext);
    }
}
