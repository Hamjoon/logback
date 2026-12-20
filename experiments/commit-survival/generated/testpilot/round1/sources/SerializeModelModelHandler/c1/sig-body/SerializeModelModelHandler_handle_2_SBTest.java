package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SerializeModelModelHandler_handle_2_SBTest {

    @Test
    public void testHandle() throws Exception {
        // Mock the ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // No configurator hint
        when(mic.getConfiguratorHint()).thenReturn(null);
        // Provide a top model
        Model topModel = mock(Model.class);
        when(mic.getTopModel()).thenReturn(topModel);
        // Stub substitution (used when file attribute is present)
        when(mic.subst("test.xml")).thenReturn("test.xml");

        // Mock the SerializeModelModel with an explicit file name
        SerializeModelModel serializeModel = mock(SerializeModelModel.class);
        when(serializeModel.getFile()).thenReturn("test.xml");

        // Spy the handler to verify the protected writeModel call
        SerializeModelModelHandler handler = spy(new SerializeModelModelHandler());

        // Invoke the method under test
        handler.handle(mic, serializeModel);

        // Verify that writeModel was called with the expected arguments
        verify(handler, times(1)).writeModel("test.xml", topModel);
    }
}
