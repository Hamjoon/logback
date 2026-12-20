package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ImportModelHandler_handle_3_STest {

    @Test
    public void testHandleAddsErrorWhenResourceMissing() throws Exception {
        // Arrange: mock the Context and the ModelInterpretationContext
        Context ctx = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(ctx);

        // ImportModel with an empty (missing) resource attribute
        ImportModel importModel = new ImportModel();
        importModel.setResource("");   // make the resource attribute empty

        // ImportModelHandler requires a Context in its constructor
        ImportModelHandler handler = new ImportModelHandler(ctx);

        // Act: invoke the method under test
        handler.handle(mic, importModel);

        // Assert: verify that an error containing the word "resource" was reported
        Mockito.verify(ctx).addError(Mockito.argThat((String msg) ->
                msg != null && msg.toLowerCase().contains("resource")));
    }
}
