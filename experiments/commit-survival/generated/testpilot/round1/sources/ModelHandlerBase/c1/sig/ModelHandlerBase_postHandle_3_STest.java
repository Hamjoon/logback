package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ModelHandlerBase_postHandle_3_STest {

    // A minimal concrete implementation of the abstract ModelHandlerBase.
    private static class DummyHandler extends ModelHandlerBase {
        @Override
        public void handle(ModelInterpretationContext intercon, Model model) {
            // no‑op
        }

        @Override
        public void end(ModelInterpretationContext intercon, Model model) {
            // no‑op
        }
    }

    @Test
    public void testPostHandle() throws Exception {
        // Arrange: create a handler and mock the collaborators.
        ModelHandlerBase handler = new DummyHandler();
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);

        // Act: invoke the method under test.
        handler.postHandle(mic, model);

        // Assert: the default implementation must not interact with the arguments.
        Mockito.verifyNoInteractions(mic, model);
    }
}
