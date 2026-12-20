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
 * Tests for {@link NOPModelHandler#handle(ModelInterpretationContext, Model)}.
 * The NOP handler is expected to perform no operation on the supplied
 * {@link ModelInterpretationContext} or {@link Model}. This test verifies that
 * the method completes without throwing and does not interact with the mocks.
 */
public class NOPModelHandler_handle_2_SBTest {

    @Test
    public void testHandle() {
        // Arrange: create the handler with a mock Context and mock collaborators
        Context mockContextForHandler = Mockito.mock(Context.class);
        NOPModelHandler handler = new NOPModelHandler(mockContextForHandler);
        ModelInterpretationContext mockInterpretationContext = Mockito.mock(ModelInterpretationContext.class);
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the method under test
        handler.handle(mockInterpretationContext, mockModel);

        // Assert: no interaction with either mock should have occurred
        Mockito.verifyNoInteractions(mockInterpretationContext, mockModel);
    }
}
