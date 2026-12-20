package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusListenerConfigHelper_addOnConsoleListenerInstance_2_SBTest {

    @Test
    public void testAddOnConsoleListenerInstance() {
        // ----- common mocks -----
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // ----- scenario 1: add() returns true, listener should be started -----
        OnConsoleStatusListener listenerTrue = Mockito.mock(OnConsoleStatusListener.class);
        Mockito.when(statusManager.add(listenerTrue)).thenReturn(true);

        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, listenerTrue);

        // verify interactions for the true‑add case
        Mockito.verify(listenerTrue).setContext(context);
        Mockito.verify(statusManager).add(listenerTrue);
        Mockito.verify(listenerTrue).start();

        // ----- reset interactions for the next scenario -----
        Mockito.reset(statusManager);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // ----- scenario 2: add() returns false, listener must NOT be started -----
        OnConsoleStatusListener listenerFalse = Mockito.mock(OnConsoleStatusListener.class);
        Mockito.when(statusManager.add(listenerFalse)).thenReturn(false);

        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, listenerFalse);

        // verify interactions for the false‑add case
        Mockito.verify(listenerFalse).setContext(context);
        Mockito.verify(statusManager).add(listenerFalse);
        Mockito.verify(listenerFalse, Mockito.never()).start();
    }
}
