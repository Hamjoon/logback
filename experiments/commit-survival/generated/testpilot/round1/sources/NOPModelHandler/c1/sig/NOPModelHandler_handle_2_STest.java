package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.NOPModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

public class NOPModelHandler_handle_2_STest {

    @Test
    public void testHandle() {
        // Arrange: create mocks for the interpretation context and the model
        ModelInterpretationContext interpretationContext = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);

        // The handler under test
        NOPModelHandler handler = new NOPModelHandler();

        // Act: invoke the method
        handler.handle(interpretationContext, model);

        // Assert: verify that the handler performed no interactions with either mock
        Mockito.verifyNoInteractions(interpretationContext, model);
    }
}
