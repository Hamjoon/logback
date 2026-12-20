package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

public class NOPSiftModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned object is not null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertThat(handler, instanceOf(NOPSiftModelHandler.class));

        // Verify that the handler holds the same Context instance that was passed in.
        // The 'context' field is defined in the superclass ModelHandlerBase.
        Field contextField = null;
        Class<?> cls = handler.getClass();
        while (cls != null) {
            try {
                contextField = cls.getDeclaredField("context");
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        assertNotNull("Unable to locate 'context' field in the class hierarchy", contextField);
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("The handler should retain the Context supplied to makeInstance", mockContext, actualContext);
    }
}
