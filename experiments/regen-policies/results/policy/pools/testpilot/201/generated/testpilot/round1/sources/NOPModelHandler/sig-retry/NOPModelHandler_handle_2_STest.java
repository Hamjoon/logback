package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

public class NOPModelHandler_handle_2_STest {

    @Test
    public void testHandle() {
        // Arrange: create mocks for the parameters
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);
        Context context = Mockito.mock(Context.class);   // NOPModelHandler needs a Context

        // Act: invoke the NOP handler
        NOPModelHandler handler = new NOPModelHandler(context);
        handler.handle(mic, model);

        // Assert: verify that the handler performed no interactions with the mocks
        Mockito.verifyNoInteractions(mic, model);
    }
}
