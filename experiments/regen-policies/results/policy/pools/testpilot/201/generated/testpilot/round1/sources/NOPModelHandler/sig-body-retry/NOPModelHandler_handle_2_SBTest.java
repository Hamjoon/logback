package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.NOPModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        // Arrange: create mocks for the parameters and the required constructor argument
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);
        NOPModelHandler handler = new NOPModelHandler(context);

        // Act: invoke the method under test
        handler.handle(mic, model);

        // Assert: verify that the handler performed no interactions with the supplied mocks
        Mockito.verifyNoInteractions(mic, model);
        // The NOP handler should also not touch the Context it was constructed with
        Mockito.verifyNoInteractions(context);
    }
}
