package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.fail;

/**
 * Tests for {@link SiftModelHandler#handle(ModelInterpretationContext, Model)}.
 *
 * The only public contract we can reliably verify without pulling in the whole
 * Logback runtime is that the method throws a {@link ModelHandlerException}
 * when the supplied {@link Model} is not a {@link SiftModel}.
 */
public class SiftModelHandler_handle_3_STest {

    @Test
    public void testHandle_nonSiftModel_throwsException() {
        // Arrange: a mock interpretation context and a generic Model (not a SiftModel)
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model notASiftModel = Mockito.mock(Model.class); // plain Model, not SiftModel

        // SiftModelHandler requires a Context; provide a mock.
        Context context = Mockito.mock(Context.class);
        SiftModelHandler handler = new SiftModelHandler(context);

        // Act & Assert: the handler must reject the wrong model type
        try {
            handler.handle(mic, notASiftModel);
            fail("Expected ModelHandlerException because the model is not a SiftModel");
        } catch (ModelHandlerException e) {
            // Expected path – nothing else to assert; the exception type is sufficient.
        }
    }
}
