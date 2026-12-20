package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.ModelHandlerException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

/**
 * Unit test for {@link ImportModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class ImportModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Arrange ------------------------------------------------------------
        // Create the handler under test
        ImportModelHandler handler = new ImportModelHandler();

        // Mock the ModelInterpretationContext and its Context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Context context = mock(Context.class);
        when(mic.getContext()).thenReturn(context);

        // Prepare an ImportModel with a known resource attribute
        ImportModel importModel = new ImportModel();
        String originalResource = "myConfig.xml";
        importModel.setResource(originalResource);

        // OptionHelper.substVars is static; we let it behave normally (no substitution)
        // (If the test environment substitutes variables, the same string will be returned.)

        // Act ----------------------------------------------------------------
        handler.handle(mic, importModel);

        // Assert -------------------------------------------------------------
        // Verify that the resource was passed (after variable substitution) to addImport
        verify(mic, times(1)).addImport(originalResource);
        // No other interactions should have occurred
        verifyNoMoreInteractions(mic);
    }
}
