package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.SerializeModelModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link SerializeModelModelHandler#handle(ModelInterpretationContext, Model)}.
 *
 * The handler is expected to accept only {@link SerializeModelModel} instances.
 * Supplying any other {@link Model} implementation must result in a
 * {@link ModelHandlerException}. This test verifies that contract.
 */
public class SerializeModelModelHandler_handle_2_STest {

    @Test(expected = ModelHandlerException.class)
    public void testHandleThrowsWhenModelIsNotSerializeModelModel() throws Exception {
        // Arrange: create the handler and mock the required context.
        SerializeModelModelHandler handler = new SerializeModelModelHandler();
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // Use a generic Model mock that is NOT a SerializeModelModel.
        Model nonSerializeModel = Mockito.mock(Model.class);

        // Act: invoke the handler – it must throw ModelHandlerException.
        handler.handle(mic, nonSerializeModel);

        // No assertions needed; the expected exception rule handles verification.
    }
}
