package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.argThat;

/**
 * Tests for {@link SerializeModelModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class SerializeModelModelHandler_handle_2_STest {

    @Test
    public void testHandle_missingFileAttribute_addsError() throws Exception {
        // Arrange: mock the interpretation context, the model and a Logback Context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        SerializeModelModel model = Mockito.mock(SerializeModelModel.class);
        Context context = Mockito.mock(Context.class);

        // Simulate a missing 'file' attribute
        Mockito.when(model.getFile()).thenReturn(null);

        // The handler requires a Context in its constructor
        SerializeModelModelHandler handler = new SerializeModelModelHandler(context);

        // Act: invoke the handler
        handler.handle(mic, model);

        // Assert: verify that an error containing the CoreConstants.MISSING_ATTRIBUTE
        // message was added to the interpretation context
        Mockito.verify(mic).addError(argThat(message ->
                message != null && message.contains(CoreConstants.MISSING_ATTRIBUTE)));
    }
}
