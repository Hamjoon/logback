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
        // Mock the Context required by the handler's constructor
        Context context = mock(Context.class);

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

        // Spy the handler to be able to verify interactions (constructor needs Context)
        SerializeModelModelHandler handler = spy(new SerializeModelModelHandler(context));

        // Invoke the method under test
        handler.handle(mic, serializeModel);

        // Verify that the handler consulted the ModelInterpretationContext correctly
        verify(mic, times(1)).getTopModel();
        verify(mic, times(1)).subst("test.xml");

        // No need to verify the private writeModel method directly; the above
        // interactions confirm that the handler attempted to write the model.
    }
}
