package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusListenerConfigHelper_addOnConsoleListenerInstance_2_SBDTest {

    @Test
    public void testAddOnConsoleListenerInstance() {
        // ---------- Scenario 1: add() returns true, listener should be started ----------
        Context context1 = Mockito.mock(Context.class);
        StatusManager statusManager1 = Mockito.mock(StatusManager.class);
        OnConsoleStatusListener listener1 = Mockito.mock(OnConsoleStatusListener.class);

        Mockito.when(context1.getStatusManager()).thenReturn(statusManager1);
        Mockito.when(statusManager1.add(listener1)).thenReturn(true);

        StatusListenerConfigHelper.addOnConsoleListenerInstance(context1, listener1);

        // verify that the listener received the context
        Mockito.verify(listener1).setContext(context1);
        // verify that the listener was added to the status manager
        Mockito.verify(statusManager1).add(listener1);
        // verify that the listener was started because the add was effective
        Mockito.verify(listener1).start();

        // ---------- Scenario 2: add() returns false, listener must NOT be started ----------
        Context context2 = Mockito.mock(Context.class);
        StatusManager statusManager2 = Mockito.mock(StatusManager.class);
        OnConsoleStatusListener listener2 = Mockito.mock(OnConsoleStatusListener.class);

        Mockito.when(context2.getStatusManager()).thenReturn(statusManager2);
        Mockito.when(statusManager2.add(listener2)).thenReturn(false);

        StatusListenerConfigHelper.addOnConsoleListenerInstance(context2, listener2);

        // verify that the listener received the context
        Mockito.verify(listener2).setContext(context2);
        // verify that the listener was added to the status manager
        Mockito.verify(statusManager2).add(listener2);
        // verify that start() was NOT called because the add was not effective
        Mockito.verify(listener2, Mockito.never()).start();
    }
}
