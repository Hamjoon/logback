package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.fail;

/**
 * Tests for {@link NOPSiftModelHandler#handle(ModelInterpretationContext, Model)}.
 * The NOP handler is expected to perform no operation and not throw any exception.
 */
public class NOPSiftModelHandler_handle_3_STest {

    @Test
    public void testHandle() {
        // Arrange: create a mock Context and the handler, plus mock collaborators
        Context context = Mockito.mock(Context.class);
        NOPSiftModelHandler handler = new NOPSiftModelHandler(context);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);

        // Act & Assert: invoking handle must not throw and must not interact with the mocks
        try {
            handler.handle(mic, model);
        } catch (ModelHandlerException e) {
            fail("handle() should not throw ModelHandlerException, but it did: " + e);
        }

        // Verify that the handler performed no interactions with the mocks
        Mockito.verifyNoInteractions(mic, model);
    }
}
