package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusListenerConfigHelper_addOnConsoleListenerInstance_2_STest {

    @Test
    public void testAddOnConsoleListenerInstance() {
        // Arrange: create a real Context and a fresh OnConsoleStatusListener
        Context context = new ContextBase();
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Act: invoke the helper method
        StatusListenerConfigHelper.addOnConsoleListenerInstance(context, listener);

        // Assert: the listener must have the context set
        assertSame("Listener should have the same context that was passed in", context, listener.getContext());

        // Assert: the listener must be registered with the context's StatusManager
        assertTrue("StatusManager should contain the listener after registration",
                context.getStatusManager().getCopyOfStatusListenerList().contains(listener));
    }
}
