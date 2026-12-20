package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusListenerModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // mock a StatusListener that also implements LifeCycle
        StatusListener sl = mock(StatusListener.class, withSettings().extraInterfaces(LifeCycle.class));
        LifeCycle lc = (LifeCycle) sl;

        // mic.peekObject() should return the same listener that the handler will use
        when(mic.peekObject()).thenReturn(sl);
        // a dummy model (not used by the method)
        Model model = mock(Model.class);

        // mock Context required by the handler's constructor
        Context context = mock(Context.class);

        // create a real handler instance (constructor needs a Context)
        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);

        // set inError = false (so the handler proceeds)
        java.lang.reflect.Field inErrorField = StatusListenerModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.set(handler, false);

        // set the statusListener field to our mock listener
        java.lang.reflect.Field slField = StatusListenerModelHandler.class.getDeclaredField("statusListener");
        slField.setAccessible(true);
        slField.set(handler, sl);

        // ----- act -----------------------------------------------------------
        handler.postHandle(mic, model);

        // ----- assert --------------------------------------------------------
        // LifeCycle.start() must have been invoked exactly once
        verify(lc, times(1)).start();

        // The object on the stack must have been popped exactly once
        verify(mic, times(1)).popObject();

        // No warning should have been added – we can assert that no additional
        // interactions with the ModelInterpretationContext occurred beyond the
        // expected peekObject and popObject calls.
        verify(mic, times(1)).peekObject();
        verifyNoMoreInteractions(mic);
    }
}
