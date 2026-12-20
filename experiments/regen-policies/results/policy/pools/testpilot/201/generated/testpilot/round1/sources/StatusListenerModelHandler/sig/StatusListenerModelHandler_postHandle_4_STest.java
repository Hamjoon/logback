package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StatusListenerModelHandler_postHandle_4_STest {

    @Test
    public void testPostHandle() {
        // ----- arrange -------------------------------------------------------
        // mock a StatusListener that also implements LifeCycle and ContextAware
        StatusListener listener = mock(StatusListener.class,
                withSettings().extraInterfaces(LifeCycle.class, ContextAware.class));

        // mock the model that returns the listener
        StatusListenerModel slModel = mock(StatusListenerModel.class);
        when(slModel.getStatusListener()).thenReturn(listener);

        // mock the context and its status manager
        StatusManager statusManager = mock(StatusManager.class);
        Context context = mock(Context.class);
        when(context.getStatusManager()).thenReturn(statusManager);

        // mock the ModelInterpretationContext to return the context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getContext()).thenReturn(context);

        // the handler under test
        StatusListenerModelHandler handler = new StatusListenerModelHandler();

        // ----- act -----------------------------------------------------------
        handler.postHandle(mic, slModel);

        // ----- assert --------------------------------------------------------
        // verify that the listener was added to the status manager
        verify(statusManager, times(1)).add(listener);

        // verify that the listener was started (LifeCycle.start())
        LifeCycle lc = (LifeCycle) listener;
        verify(lc, times(1)).start();

        // verify that the listener received the context (ContextAware.setContext())
        ContextAware ca = (ContextAware) listener;
        verify(ca, times(1)).setContext(context);
    }
}
