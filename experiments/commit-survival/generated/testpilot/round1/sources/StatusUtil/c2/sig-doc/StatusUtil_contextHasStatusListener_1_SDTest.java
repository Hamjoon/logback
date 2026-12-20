package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_contextHasStatusListener_1_SDTest {

    @Test
    public void testContextHasStatusListener() {
        // Create a fresh Context with no listeners attached.
        Context context = new ContextBase();

        // Initially the context should not have any StatusListener registered.
        assertFalse("Context should report no StatusListener when none are added",
                StatusUtil.contextHasStatusListener(context));

        // Register a simple console listener.
        StatusListener consoleListener = new OnConsoleStatusListener();
        context.getStatusManager().add(consoleListener);

        // Now the utility method must report that a listener is present.
        assertTrue("Context should report a StatusListener after one is added",
                StatusUtil.contextHasStatusListener(context));
    }
}
