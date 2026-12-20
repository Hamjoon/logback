package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.processor.SerializeModelModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class SerializeModelModelHandler_handle_2_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // ----- Arrange -------------------------------------------------------
        // Mock the ModelInterpretationContext
        ModelInterpretationContext context = mock(ModelInterpretationContext.class);
        when(context.getConfiguratorHint()).thenReturn(null);
        Model topModel = mock(Model.class);
        when(context.getTopModel()).thenReturn(topModel);
        // subst is only used when a file name is supplied; we return the same string
        when(context.subst(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // Mock the SerializeModelModel (the model passed to the handler)
        SerializeModelModel serializeModel = mock(SerializeModelModel.class);
        // No file attribute -> default file name generation path
        when(serializeModel.getFile()).thenReturn(null);

        // Spy the handler so we can verify the protected writeModel call
        SerializeModelModelHandler handler = spy(new SerializeModelModelHandler());

        // Stub out the actual file‑writing to avoid I/O
        doNothing().when(handler).writeModel(anyString(), eq(topModel));

        // ----- Act -----------------------------------------------------------
        handler.handle(context, serializeModel);

        // ----- Assert --------------------------------------------------------
        // Capture the filename used in writeModel
        ArgumentCaptor<String> fileCaptor = ArgumentCaptor.forClass(String.class);
        verify(handler, times(1)).writeModel(fileCaptor.capture(), eq(topModel));

        String generatedFileName = fileCaptor.getValue();
        // The default file name must start with "logback-" and end with ".xml"
        assertThat(generatedFileName, allOf(startsWith("logback-"), endsWith(".xml")));

        // Verify that no warning or error was logged (addWarn/addError are protected;
        // we rely on the fact that writeModel was invoked, which only happens on the
        // successful path).
    }
}
