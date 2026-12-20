package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.assertTrue;

public class StatusListenerConfigHelper_installIfAsked_1_SBTest {

    @Test
    public void testInstallIfAsked() {
        final String key = CoreConstants.STATUS_LISTENER_CLASS_KEY;
        final String original = System.getProperty(key);
        try {
            // ----- scenario 1 : property is set, listener should be installed -----
            System.setProperty(key, OnConsoleStatusListener.class.getName());

            Context context = Mockito.mock(Context.class);
            StatusManager statusManager = Mockito.mock(StatusManager.class);
            Mockito.when(context.getStatusManager()).thenReturn(statusManager);

            StatusListenerConfigHelper.installIfAsked(context);

            ArgumentCaptor<StatusListener> captor = ArgumentCaptor.forClass(StatusListener.class);
            Mockito.verify(statusManager).add(captor.capture());
            StatusListener installed = captor.getValue();
            assertTrue("Installed listener should be an OnConsoleStatusListener",
                    installed instanceof OnConsoleStatusListener);

            // ----- scenario 2 : property is absent, no listener should be added -----
            Mockito.reset(statusManager);
            System.clearProperty(key);

            StatusListenerConfigHelper.installIfAsked(context);

            Mockito.verify(statusManager, Mockito.never()).add(Mockito.any(StatusListener.class));
        } finally {
            // restore original system property state
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
