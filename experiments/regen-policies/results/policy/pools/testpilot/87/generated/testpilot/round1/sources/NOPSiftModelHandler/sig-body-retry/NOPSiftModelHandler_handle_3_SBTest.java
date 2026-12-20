package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Tests the {@link NOPSiftModelHandler#handle(ModelInterpretationContext, Model)} method.
 * The handler is a no‑op implementation, therefore the test verifies that invoking
 * the method does not throw and does not interact with the supplied arguments.
 */
public class NOPSiftModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Arrange: create the handler with a mocked Context and mock collaborators
        Context context = Mockito.mock(Context.class);
        NOPSiftModelHandler handler = new NOPSiftModelHandler(context);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);

        // Act: invoke the method under test
        handler.handle(mic, model);

        // Assert: no exception was thrown and the handler performed no interaction
        verifyNoInteractions(mic, model);
    }
}
