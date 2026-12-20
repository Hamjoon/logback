package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.NOPModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class NOPModelHandler_handle_2_STest {

    @Test
    public void testHandle() {
        // Arrange: create mocks for the context and the model
        ModelInterpretationContext context = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);

        // Act: invoke the NOP handler
        NOPModelHandler handler = new NOPModelHandler();
        handler.handle(context, model);

        // Assert: the handler must not interact with either mock (no‑op behavior)
        Mockito.verifyNoInteractions(context, model);
    }
}
