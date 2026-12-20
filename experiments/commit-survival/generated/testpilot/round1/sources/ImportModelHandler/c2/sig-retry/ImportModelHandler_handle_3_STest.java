package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit test for {@link ImportModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class ImportModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Mock the Logback Context required by the handler and the MIC.
        Context context = Mockito.mock(Context.class);

        // Create a real ModelInterpretationContext (spied) so that we can
        // verify the call to importModel(String).  Using a spy also gives us
        // a concrete instance that actually contains the importModel method.
        ModelInterpretationContext mic = Mockito.spy(new ModelInterpretationContext(context));

        // Mock an ImportModel that supplies a file name (the attribute used by
        // ImportModelHandler when the resource attribute is not present).
        ImportModel importModel = Mockito.mock(ImportModel.class);
        Mockito.when(importModel.getFile()).thenReturn("test-config.xml");

        // The handler under test – it needs a Context in its constructor.
        ImportModelHandler handler = new ImportModelHandler(context);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        handler.handle(mic, importModel);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Verify that the interpretation context was asked to import the exact
        // resource supplied by the ImportModel.
        Mockito.verify(mic, Mockito.times(1)).importModel("test-config.xml");
    }
}
