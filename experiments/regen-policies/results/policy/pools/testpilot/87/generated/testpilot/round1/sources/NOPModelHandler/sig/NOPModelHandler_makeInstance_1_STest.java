package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.NOPModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test class for {@link NOPModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class NOPModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mock collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPModelHandler handler = NOPModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is non‑null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertThat("Returned object should be an instance of NOPModelHandler",
                handler, Matchers.instanceOf(NOPModelHandler.class));

        // Additional sanity check: a second call also returns a valid NOPModelHandler
        NOPModelHandler secondHandler = NOPModelHandler.makeInstance(mockContext, mockMic);
        assertNotNull("Second call to makeInstance should not return null", secondHandler);
        assertThat("Second call should also return an NOPModelHandler",
                secondHandler, Matchers.instanceOf(NOPModelHandler.class));
    }
}
