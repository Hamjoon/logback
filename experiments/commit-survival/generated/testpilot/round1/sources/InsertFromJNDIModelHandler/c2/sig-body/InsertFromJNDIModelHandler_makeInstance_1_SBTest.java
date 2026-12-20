package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class InsertFromJNDIModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        InsertFromJNDIModelHandler handler = (InsertFromJNDIModelHandler)
                InsertFromJNDIModelHandler.makeInstance(mockContext, mockIC);

        // Assert: verify the returned object
        assertNotNull("Handler should not be null", handler);
        assertThat("Handler should be an instance of InsertFromJNDIModelHandler",
                handler, Matchers.instanceOf(InsertFromJNDIModelHandler.class));
        // The handler should retain the context supplied to the factory method
        assertSame("Handler's context should be the mock context supplied",
                mockContext, handler.getContext());
    }
}
