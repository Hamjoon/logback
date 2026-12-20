package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class StatusListenerConfigHelper_installIfAsked_1_SBTest {

    @Test
    public void testInstallIfAsked() {
        // Ensure the system property is not set initially.
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);

        // Mock a Context to verify interactions.
        Context context = Mockito.mock(Context.class);

        // 1) When the property is absent, installIfAsked should do nothing.
        StatusListenerConfigHelper.installIfAsked(context);
        Mockito.verify(context, Mockito.never())
                .addStatusListener(Mockito.any(StatusListener.class));

        // 2) When the property is set to a valid listener class, the listener should be added.
        System.setProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY,
                OnConsoleStatusListener.class.getName());

        StatusListenerConfigHelper.installIfAsked(context);

        // Capture the listener that was added to the context.
        ArgumentCaptor<StatusListener> captor = ArgumentCaptor.forClass(StatusListener.class);
        Mockito.verify(context, Mockito.times(1)).addStatusListener(captor.capture());

        StatusListener addedListener = captor.getValue();
        assertNotNull("A StatusListener should have been added", addedListener);
        assertTrue("The added listener should be an instance of OnConsoleStatusListener",
                addedListener instanceof OnConsoleStatusListener);

        // Clean up the system property for other tests.
        System.clearProperty(CoreConstants.STATUS_LISTENER_CLASS_KEY);
    }
}
