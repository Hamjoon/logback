package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.fail;

/**
 * Unit test for {@link SiftModelHandler#handle(ModelInterpretationContext, Model)}.
 * The test verifies that the handler throws a {@link ModelHandlerException}
 * when it receives a model that is not an instance of {@link SiftModel}.
 */
public class SiftModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // Arrange: create a handler, a mock interpretation context and a generic Model
        SiftModelHandler handler = new SiftModelHandler();
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model nonSiftModel = Mockito.mock(Model.class); // not a SiftModel

        // Act & Assert: the handler must reject the wrong model type
        try {
            handler.handle(mic, nonSiftModel);
            fail("Expected ModelHandlerException because the model is not a SiftModel");
        } catch (ModelHandlerException e) {
            // Expected path – optionally verify the message contains useful information
            String msg = e.getMessage();
            // The exact message is implementation‑dependent; we only assert it is non‑null
            assert msg != null && !msg.isEmpty();
        }
    }
}
