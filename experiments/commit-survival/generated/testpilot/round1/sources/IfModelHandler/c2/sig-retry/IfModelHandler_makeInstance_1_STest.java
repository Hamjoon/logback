package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class IfModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = IfModelHandler.makeInstance(mockContext, mockIc);

        // Assert: the returned handler must be non‑null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of IfModelHandler",
                handler instanceof IfModelHandler);

        // Verify that the internal fields were correctly initialised.
        // ModelHandlerBase provides public getters for these fields, so we use them
        // instead of reflection (the fields are not directly accessible in the current version).
        Context actualContext = ((IfModelHandler) handler).getContext();
        assertSame("The handler's context must be the same instance passed to makeInstance",
                mockContext, actualContext);

        ModelInterpretationContext actualIc = ((IfModelHandler) handler).getInterpretationContext();
        assertSame("The handler's ModelInterpretationContext must be the same instance passed to makeInstance",
                mockIc, actualIc);
    }
}
