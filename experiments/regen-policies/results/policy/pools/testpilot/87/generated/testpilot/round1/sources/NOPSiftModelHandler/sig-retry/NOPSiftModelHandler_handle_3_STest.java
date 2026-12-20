package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.fail;

/**
 * Tests for {@link NOPSiftModelHandler#handle(ModelInterpretationContext, Model)}.
 * The handler is a no‑op implementation; therefore the test verifies that
 * invoking {@code handle} does not interact with the supplied
 * {@link ModelInterpretationContext} and does not throw any exception.
 */
public class NOPSiftModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Arrange: create a mock interpretation context, a mock Logback Context,
        // and a concrete model instance.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context logbackContext = Mockito.mock(Context.class);
        Model model = new SiftModel(); // any Model implementation is acceptable

        // Act: invoke the NOP handler.
        NOPSiftModelHandler handler = new NOPSiftModelHandler(logbackContext);
        handler.handle(mic, model);

        // Assert: no exception was thrown and the mock interpretation context received no interactions.
        Mockito.verifyNoMoreInteractions(mic);
    }
}
