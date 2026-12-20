package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ModelHandlerBase_postHandle_3_STest {

    // A minimal concrete implementation of ModelHandlerBase that only satisfies the constructor requirement.
    private static class DummyHandler extends ModelHandlerBase {
        DummyHandler(Context context) {
            super(context);
        }
    }

    @Test
    public void testPostHandle() throws Exception {
        // Arrange: create a handler with a mocked Context and mock the other collaborators.
        Context mockContext = Mockito.mock(Context.class);
        ModelHandlerBase handler = new DummyHandler(mockContext);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);

        // Act: invoke the method under test.
        handler.postHandle(mic, model);

        // Assert: the default implementation must not interact with the arguments.
        Mockito.verifyNoInteractions(mic, model);
    }
}
