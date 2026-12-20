package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link SiftModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class SiftModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mock collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        SiftModelHandler handler = SiftModelHandler.makeInstance(mockContext, mockIC);

        // Assert: verify the returned instance is correctly constructed
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned object should be an instance of SiftModelHandler",
                handler instanceof SiftModelHandler);
        // The handler should retain the context supplied to the factory method
        assertSame("Handler's context should be the same as the one supplied",
                mockContext, handler.getContext());
    }
}
