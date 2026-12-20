package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ElseModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ElseModelHandler.makeInstance(mockContext, mockIc);

        // Assert: the returned handler is not null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of ElseModelHandler",
                handler instanceof ElseModelHandler);

        // Verify that the handler holds the same Context instance that was passed in.
        // ModelHandlerBase (via ContextAwareBase) provides a public getContext() method,
        // so we can use it directly instead of reflection.
        assertSame("Handler should store the Context supplied to makeInstance",
                mockContext, handler.getContext());
    }
}
