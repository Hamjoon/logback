package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link SiftModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class SiftModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        SiftModelHandler handler = SiftModelHandler.makeInstance(mockContext, mockIc);

        // Assert: the returned handler is not null and its context is correctly set
        assertNotNull("makeInstance should not return null", handler);
        assertSame("Handler's context should be the one supplied", mockContext, handler.getContext());

        // Additional sanity check: the handler should be an instance of the expected class
        assertTrue("Handler should be an instance of SiftModelHandler",
                handler instanceof SiftModelHandler);
    }
}
