package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.model.ImportModel;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.ModelHandlerException;
import org.junit.Test;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link ImportModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class ImportModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Arrange ------------------------------------------------------------
        // Mock the Context that the handler needs
        Context context = mock(Context.class);

        // Create the handler under test (the constructor requires a Context)
        ImportModelHandler handler = new ImportModelHandler(context);

        // Mock the ModelInterpretationContext and make it return the mocked Context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getContext()).thenReturn(context);

        // Prepare an ImportModel with a known resource attribute
        ImportModel importModel = new ImportModel();
        String originalResource = "myConfig.xml";
        importModel.setResource(originalResource);

        // Act ----------------------------------------------------------------
        handler.handle(mic, importModel);

        // Assert -------------------------------------------------------------
        // Verify that the resource (after variable substitution) was added.
        // ImportModelHandler calls mic.addImport(resource, "resource").
        verify(mic, times(1)).addImport(originalResource, "resource");

        // No other interactions should have occurred with the ModelInterpretationContext
        verifyNoMoreInteractions(mic);
    }
}
