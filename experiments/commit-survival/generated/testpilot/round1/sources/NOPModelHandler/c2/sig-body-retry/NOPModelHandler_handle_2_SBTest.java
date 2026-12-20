package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;

/**
 * Tests for {@link NOPModelHandler#handle(ModelInterpretationContext, Model)}.
 * The NOP handler is expected to perform no operations on the supplied
 * {@link ModelInterpretationContext} or {@link Model}. This test verifies that
 * the method completes without throwing and that it does not interact with the
 * provided mocks.
 */
public class NOPModelHandler_handle_2_SBTest {

    @Test
    public void testHandle() {
        // Arrange: create a NOPModelHandler with a mocked Context and mock dependencies
        Context mockContext = mock(Context.class);
        NOPModelHandler handler = new NOPModelHandler(mockContext);
        ModelInterpretationContext mockInterpretationContext = mock(ModelInterpretationContext.class);
        Model mockModel = mock(Model.class);

        // Act: invoke the handle method
        handler.handle(mockInterpretationContext, mockModel);

        // Assert: no interactions should have occurred on either mock
        verifyNoInteractions(mockInterpretationContext, mockModel);
    }
}
