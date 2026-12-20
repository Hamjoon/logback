package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NOPSiftModelHandler#handle(ModelInterpretationContext, Model)}.
 * The NOP handler is expected to perform no operations and not interact with
 * the supplied {@link ModelInterpretationContext} or {@link Model}.
 */
public class NOPSiftModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Arrange: create mocks for the parameters
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);
        Context context = Mockito.mock(Context.class);

        // Act: invoke the NOP handler
        NOPSiftModelHandler handler = new NOPSiftModelHandler(context);
        handler.handle(mic, model);

        // Assert: no interactions should have occurred with either mock
        Mockito.verifyNoInteractions(mic, model);
    }
}
