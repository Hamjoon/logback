package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = IfModelHandler.makeInstance(mockContext, mockIc);

        // Assert: a non‑null handler is returned and it is of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of IfModelHandler",
                handler instanceof IfModelHandler);

        // Use reflection to verify that the internal fields were set correctly
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("The context field should contain the supplied Context instance",
                mockContext, actualContext);

        Field icField = ModelHandlerBase.class.getDeclaredField("ic");
        icField.setAccessible(true);
        Object actualIc = icField.get(handler);
        assertSame("The ic field should contain the supplied ModelInterpretationContext instance",
                mockIc, actualIc);
    }
}
