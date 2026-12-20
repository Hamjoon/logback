package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = IfModelHandler.makeInstance(mockContext, mockIc);

        // Assert: the returned object is not null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of IfModelHandler",
                handler instanceof IfModelHandler);

        // Assert: the handler holds the same Context instance that was passed in
        // The Context field is declared in ModelHandlerBase (the superclass)
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Handler should retain the supplied Context instance", mockContext, actualContext);

        // Verify that the ModelInterpretationContext argument is not used during construction
        // In newer Mockito versions the method is called verifyNoInteractions
        Mockito.verifyNoInteractions(mockIc);
    }
}
