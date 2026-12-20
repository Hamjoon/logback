package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.NOPModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class NOPModelHandler_handle_2_STest {

    @Test
    public void testHandle() {
        // Arrange: create mocks for the parameters
        Context mockContextForHandler = mock(Context.class);
        ModelInterpretationContext mockInterpretationContext = mock(ModelInterpretationContext.class);
        Model mockModel = mock(Model.class);

        // The NOP handler under test – it requires a Context in its constructor
        NOPModelHandler handler = new NOPModelHandler(mockContextForHandler);

        // Act: invoke the method
        handler.handle(mockInterpretationContext, mockModel);

        // Assert: verify that the handler performed no interactions with either mock
        verifyNoInteractions(mockInterpretationContext, mockModel);
    }
}
