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

        // create a real handler instance and inject the needed state via reflection
        StatusListenerModelHandler handler = new StatusListenerModelHandler();

        // set inError = false
        java.lang.reflect.Field inErrorField = StatusListenerModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.set(handler, false);

        // set the statusListener field to our mock
        java.lang.reflect.Field slField = StatusListenerModelHandler.class.getDeclaredField("statusListener");
        slField.setAccessible(true);
        slField.set(handler, sl);

        // spy the handler so we can stub isEffectivelyAdded() and verify addWarn()
        StatusListenerModelHandler spyHandler = Mockito.spy(handler);
        // force isEffectivelyAdded() to return true
        doReturn(true).when(spyHandler).isEffectivelyAdded();

        // ----- act -----------------------------------------------------------
        spyHandler.postHandle(mic, model);

        // ----- assert --------------------------------------------------------
        // LifeCycle.start() must have been invoked
        verify(lc, times(1)).start();
        // The object on the stack must have been popped
        verify(mic, times(1)).popObject();
        // No warning should have been added because the peeked object matches
        verify(spyHandler, never()).addWarn(anyString());
    }
}
