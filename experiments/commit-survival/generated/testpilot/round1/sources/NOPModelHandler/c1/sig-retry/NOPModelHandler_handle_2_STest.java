package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.NOPModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

public class NOPModelHandler_handle_2_STest {

    @Test
    public void testHandle() {
        // Arrange: create mocks for the interpretation context, the model and the required Context
        ModelInterpretationContext interpretationContext = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);
        Context context = Mockito.mock(Context.class);

        // The handler under test – it needs a Context in its constructor
        NOPModelHandler handler = new NOPModelHandler(context);

        // Act: invoke the method
        handler.handle(interpretationContext, model);

        // Assert: verify that the handler performed no interactions with either mock
        Mockito.verifyNoInteractions(interpretationContext, model);
    }
}
