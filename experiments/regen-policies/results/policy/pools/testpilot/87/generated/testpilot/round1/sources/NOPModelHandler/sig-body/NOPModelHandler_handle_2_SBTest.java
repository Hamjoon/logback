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
        // Arrange: create the handler and mock collaborators
        NOPModelHandler handler = new NOPModelHandler();
        ModelInterpretationContext mockContext = Mockito.mock(ModelInterpretationContext.class);
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the method under test
        handler.handle(mockContext, mockModel);

        // Assert: no interaction with either mock should have occurred
        Mockito.verifyNoInteractions(mockContext, mockModel);
    }
}
